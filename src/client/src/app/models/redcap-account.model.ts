export type RedcapSessionCardinalityType = 'UNIQUE' | 'UNIQUE_ACTIVE' | 'MULTIPLE';

export interface RedcapAccount {
    serverUrl: string;
    apiToken: string;
    sessionCardinalityType: RedcapSessionCardinalityType
}
