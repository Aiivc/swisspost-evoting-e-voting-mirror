/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
export interface IVoterPortalConfig {
  identification: string;
  contestsCapabilities: IContestsCapabilities;
  platformRootCA: string;
  translatePlaceholders?: ITranslatePlaceholders;

}

export interface IContestsCapabilities {
  writeIns: boolean;
}

export interface ITranslatePlaceholders {
  en: ITranslatePlaceholderObject,
  de: ITranslatePlaceholderObject,
  fr: ITranslatePlaceholderObject,
  it: ITranslatePlaceholderObject,
  rm: ITranslatePlaceholderObject,
}

export interface ITranslatePlaceholderObject {
  [key: string]: string
}
