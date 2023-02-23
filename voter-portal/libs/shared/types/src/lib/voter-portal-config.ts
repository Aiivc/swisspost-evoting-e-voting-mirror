/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
import {Identification} from './identification';

export interface IVoterPortalConfig {
  identification: Identification;
  contestsCapabilities: IContestsCapabilities;
  platformRootCA: string;
  translatePlaceholders?: ITranslatePlaceholders;
  header: IHeaderConfig;
}

export interface IContestsCapabilities {
  writeIns: boolean;
}

export interface ITranslatePlaceholders {
  en: ITranslatePlaceholderObject;
  de: ITranslatePlaceholderObject;
  fr: ITranslatePlaceholderObject;
  it: ITranslatePlaceholderObject;
  rm: ITranslatePlaceholderObject;
}

export interface ITranslatePlaceholderObject {
  [key: string]: string;
}

export interface IHeaderConfig {
  logoPath: { desktop: string, mobile: string };
  logoHeight: { desktop: number, mobile: number };
  reverse?: boolean;
  background?: string;
  bars?: IHeaderBarConfig[];
}

export interface IHeaderBarConfig {
  height: { desktop: number, mobile: number };
  color: string;
}
