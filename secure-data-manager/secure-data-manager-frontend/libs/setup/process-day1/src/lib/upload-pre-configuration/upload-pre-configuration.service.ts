/*
 * (c) Copyright 2024 Swiss Post Ltd.
 */
import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {ConfigurationFile} from '@sdm/shared-util-types';
import {EMPTY, Observable, of, Subject, switchMap} from 'rxjs';

@Injectable({
	providedIn: 'root',
})
export class UploadPreConfigurationService {
	private url = '/sdm-setup/upload-pre-configuration';

	constructor(private httpClient: HttpClient) {}
  
	upload(configurationFile: File): void {
	  const formData = new FormData();
	  formData.append('file', configurationFile);
	  this.httpClient.post(this.url, formData).subscribe();
	}
  
	parse(configurationFile: File): Observable<ConfigurationFile> {
	  if (!configurationFile) return EMPTY;
  
	  return this.readXML(configurationFile).pipe(
		switchMap((config) => {
		  const alias = this.getProperty(config, 'contestIdentification');
		  const date = this.getProperty(config, 'contestDate');
		  if (!alias || !date) return EMPTY;
  
		  const descriptions: ConfigurationFile['descriptions'] = {};
		  Array.from(config.querySelectorAll('contestDescriptionInfo')).forEach(
			(info) => {
			  const language = this.getProperty(info, 'language');
			  const title = this.getProperty(info, 'contestDescription');
			  if (language && title) descriptions[language] = title;
			},
		  );
		  if (!Object.entries(descriptions).length) return EMPTY;
  
		  return of({ alias, date, descriptions });
		}),
	  );
	}
  
	private readXML(file: File): Observable<XMLDocument> {
	  const xmlSource = new Subject<XMLDocument>();
	  const fileReader = new FileReader();
  
	  fileReader.addEventListener('load', (event) => {
		if (!event.target) return;
		const { result } = event.target;
  
		if (typeof result !== 'string') return;
		const parser = new DOMParser();
		const xml = parser.parseFromString(result, 'text/xml');
  
		if (!xml) return;
		xmlSource.next(xml);
	  });
  
	  fileReader.addEventListener('loadend', () => xmlSource.complete());
  
	  fileReader.readAsText(file);
  
	  return xmlSource.asObservable();
	}
  
	private getProperty(parent: Document | Element, propertyName: string) {
	  return parent.querySelector(propertyName)?.textContent ?? '';
	}
}
