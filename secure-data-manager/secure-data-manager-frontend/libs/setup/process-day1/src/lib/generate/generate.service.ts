import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';

@Injectable({
  providedIn: 'root',
})
export class GenerateService {
  private url = 'sdm-setup/generate';

  constructor(private http: HttpClient) {}

  generate(): void {
    this.http.post(this.url, null).subscribe();
  }
}
