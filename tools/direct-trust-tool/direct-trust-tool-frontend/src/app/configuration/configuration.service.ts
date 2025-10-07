/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Injectable} from "@angular/core";
import {API_BASE_PATH, EvotingComponent, EvotingComponents} from "../app.module";
import {HttpClient} from "@angular/common/http";
import {map, Observable} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class ConfigurationService {

  constructor(private http: HttpClient) {
    this.getAvailableStates();
  }

  public getAvailableComponents(): Observable<EvotingComponent[]> {
    // get the list of available components
    return this.http.get(`${API_BASE_PATH}/configuration/available/components`).pipe(
      map((value) => {
        return (<string[]>value)
          .map(component => EvotingComponents[component])
          .sort((a, b) => a.label.localeCompare(b.label));
      })
    );
  }

  public getAvailableStates(): Observable<string[]> {
    // get the list of available states
    return this.http.get(`${API_BASE_PATH}/configuration/available/states`).pipe(
      map((value) => {
        return (<string[]>value)
          .sort((a, b) => a.localeCompare(b));
      })
    );
  }

  public getCertificateDefaultValue(): Observable<CertificateDefaultValue> {
    return this.http.get(`${API_BASE_PATH}/configuration/default/certificate`).pipe(
      map(value => <CertificateDefaultValue>value),
    );
  }
}

export interface CertificateDefaultValue {
  country: string;
  state: string;
  locality: string;
  organisation: string;
}
