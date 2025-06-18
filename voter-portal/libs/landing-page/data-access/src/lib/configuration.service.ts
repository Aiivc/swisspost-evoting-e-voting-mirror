/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Observable} from "rxjs";

export abstract class ConfigurationService {

	abstract getLayout(): Observable<string>;
}
