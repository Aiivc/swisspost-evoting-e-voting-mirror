/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {EvotingComponent, EvotingComponents, Phase} from "./app.module";
import {retry} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class PhaseService {

  private readonly API_BASE_PATH = 'http://localhost:8080/api/direct-trust'

  private _currentPhase: Phase | null;
  private _currentComponents: EvotingComponent[] = [];
  private _sessionId: string;


  constructor(private http: HttpClient) {
    this._currentPhase = null;

    this._sessionId = localStorage.getItem("sessionId") || '';
    if (!this._sessionId) {
      this.http.post(`${this.API_BASE_PATH}/session`, {}, {responseType: 'text'}).pipe(
        retry({delay: 1000})
      ).subscribe(
        (sessionId: string) => {
          this._sessionId = sessionId;
          localStorage.setItem("sessionId", this._sessionId);
          this.findPhase()
        }
      );
    } else {
      this.findPhase()
    }
  }

  private findPhase() {
    if (!this._sessionId) {
      return;
    }

    this.http.get(`${this.API_BASE_PATH}/session/${this._sessionId}`).pipe(
      retry({delay: 1000})
    ).subscribe(
      (phase) => this._currentPhase = (<any>Phase)[<string>phase]
    );

    this.http.get(`${this.API_BASE_PATH}/key-store/${this._sessionId}/names`).pipe(
      retry({delay: 1000})
    ).subscribe(
      (components) => this._currentComponents = (<string[]>components)
        .map(component => EvotingComponents[component])
    );
  }

  get sessionId() {
    return this._sessionId;
  }

  get component() {
    return this._currentComponents;
  }

  get currentPhase() {
    return this._currentPhase;
  }

  public generateKeyStore(keyStoreProperties: KeyStoreProperties) {
    if (!this._sessionId) {
      return;
    }
    void this.http.post(`${this.API_BASE_PATH}/key-store/${this._sessionId}`, keyStoreProperties)
      .subscribe(value => this.findPhase());
  }

  public importKey(formData: FormData) {
    if (!this._sessionId) {
      return;
    }
    void this.http.post(`${this.API_BASE_PATH}/public-keys/${this._sessionId}`, formData)
      .subscribe(value => this.findPhase());
  }

  downloadPublicKeys() {
    if (!this._sessionId) {
      return;
    }
    void this.http.get(`${this.API_BASE_PATH}/public-keys/${this._sessionId}`, {responseType: "text"})
      .subscribe(value => {
        const src = `data:text/csv;base64,${value}`;
        const link = document.createElement("a")
        link.href = src
        link.download = "components_public_key.zip"
        link.click()
        link.remove()
      });
  }

  downloadKeyStores() {
    if (!this._sessionId) {
      return;
    }
    void this.http.get(`${this.API_BASE_PATH}/key-store/${this._sessionId}`, {responseType: "text"})
      .subscribe(value => {
        const src = `data:text/csv;base64,${value}`;
        const link = document.createElement("a")
        link.href = src
        link.download = "key_stores.zip"
        link.click()
        link.remove()

        setTimeout(() => {
          alert("The keystore have been downloaded. The data will be reset.")
          this.reset()
        }, 1000);
      });
  }

  reset() {
    if (!this._sessionId) {
      return;
    }
    void this.http.delete(`${this.API_BASE_PATH}/session/${this._sessionId}`)
      .subscribe(value => this.findPhase());
  }
}


export class KeyStoreProperties {
  public validUntil: string = '';
  public commonName: string = '';
  public country: string = '';
  public state: string = '';
  public locality: string = '';
  public organisation: string = '';
  public wantedComponents: string[] = [];
}
