import {UUID} from "angular2-uuid";
import {Utterance} from "./utterance.model";
import {ParamEntry} from "./param-entry.model";

export class DecisionNode {
    id: string;
    uuid: string;
    label: string;

    constructor() {
        this.id = '';
        this.uuid = UUID.UUID();
        this.label = 'DECISION NODE';
    }

    toString(): string{
        return this.label;
    }

}
