import {Response} from "./response.model";

export class DomainIntent {
    private _intent: string | undefined;
    private _entities: string[] | undefined;


    constructor() {
    }


    get intent(): string | undefined {
        return this._intent;
    }

    set intent(value: string | undefined) {
        this._intent = value;
    }

    get entities(): string[] {
        if (!this._entities)
            this._entities = [];
        return this._entities;
    }

    toYaml() : string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("- " + this.intent + ":");

        if (this.entities.length > 0) {
            sb.push("\n");
            sb.push("    use_entities:");
            this.entities.forEach( entity => {
                sb.push("\n");
                sb.push("      - " + entity );
            });
        } else {
            sb.push("\n");
            sb.push("    use_entities: []");
        }

        return sb.join("");
    }
}
