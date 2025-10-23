import {ParamEntry} from "./param-entry.model";

export interface ApiRequestInput {
    url: string;
    method: 'GET' | 'POST' | 'PUT' | 'DELETE' | 'PATCH' ;
    headers?: ParamEntry[];
    queryParams?: ParamEntry[];
    body?: string;
}
