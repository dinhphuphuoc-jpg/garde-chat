import {Intent} from "./intent.model";

export class Nlu {
    private _version: string = 'version: "3.0"';
    private _intents: Intent[] | undefined;
    
    constructor() {
    }


    get version(): string {
        return this._version;
    }

    get intents(): Intent[] {
        if (!this._intents)
            this._intents = [];
        return this._intents;
    }
    
    toYaml() : string {
        let sb: string[] = [];
        // sb.push(this.version);
        sb.push("\nnlu:");
        this.intents.forEach(intent => {
            sb.push(intent.toYaml());
        });
        return sb.join("");
    }
}
