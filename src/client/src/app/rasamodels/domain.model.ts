import {Response} from "./response.model";
import {DomainIntent} from "./domainIntent.model";
import {DomainSlot} from "./domainSlot.model";

export class Domain {
    private _version: string = "version: '3.1'";
    private _intents: DomainIntent[] | undefined;
    private _entities: string [] | undefined;
    private _slots: DomainSlot[] | undefined
    private _responses: Response[] | undefined;
    private _actions: string[] | undefined;


    constructor() {
    }

    get version(): string {
        return this._version;
    }

    get intents(): DomainIntent[] {
        if (!this._intents)
            this._intents = [];
        return this._intents;
    }

    get entities(): string[] {
        if (!this._entities)
            this._entities = [];
        return this._entities;
    }

    get slots(): DomainSlot[] {
        if (!this._slots)
            this._slots = [];
        return this._slots;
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
                sb.push(intent.toYaml())
            });
        }

        if (this.entities.length > 0) {
            sb.push("\n");
            sb.push("entities:");
            this.entities.forEach( entity => {
                sb.push("\n");
                sb.push("- " + entity);
            });
        }

        if (this.slots.length > 0) {
            sb.push("\n");
            sb.push("slots:");
            this.slots.forEach( slot => {
               sb.push(slot.toYaml());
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
