import {Response} from "./response.model";

export class Domain {
    private _version: string = "version: '3.1'";
    private _intents: string[] | undefined;
    private _responses: Response[] | undefined;
    private _actions: string[] | undefined;


    constructor() {
    }

    get version(): string {
        return this._version;
    }

    get intents(): string[] {
        if (!this._intents)
            this._intents = [];
        return this._intents;
    }

    get responses(): Response[]  {
        if (!this._responses)
            this._responses = [];
        return this._responses;
    }

    get actions(): string[]  {
        if (!this._actions)
            this._actions = [];
        return this._actions;
    }
    
    toYaml() : string {
        let sb: string[] = [];
        sb.push(this.version);
        sb.push("\n");
        sb.push("recipe: default.v1");
        sb.push("\n");
        sb.push("session_config:");
        sb.push("\n");
        sb.push("  session_expiration_time: 60");
        sb.push("\n");
        sb.push("  carry_over_slots_to_new_session: true");

        if (this.intents.length > 0) {
            sb.push("\n");
            sb.push("intents:");
            this.intents.forEach( intent => {
                sb.push("\n");
                sb.push("- " + intent + ":");
                sb.push("\n");
                sb.push("    use_entities: []");
            });
        }

        if (this.responses.length > 0) {
            sb.push("\n");
            sb.push("responses:");
            this.responses.forEach(response => {
                sb.push(response.toYaml());
            });
        }

        //adding a actions section:
        if (this.actions.length > 0) {
            sb.push("\n");
            sb.push("actions:");
            this.actions.forEach( action => {
                sb.push("\n");
                sb.push("- " + action);
            });
        }


        return sb.join("");

    }
}
