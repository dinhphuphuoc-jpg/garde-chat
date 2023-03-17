import {Response} from "./response.model";

export class DomainSlot {
    private _name: string | undefined;
    private _type: string | undefined;


    constructor() {
    }
    //this is  a test comment.


    get name(): string | undefined {
        return this._name;
    }

    set name(value: string | undefined) {
        this._name = value;
    }

    get type(): string | undefined {
        return this._type;
    }

    set type(value: string | undefined) {
        this._type = value;
    }

    toYaml() : string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("  " + this.name + ":");
        sb.push("\n");
        sb.push("    type: " + this.type);
        sb.push("\n");
        sb.push("    influence_conversation: false");
        sb.push("\n");
        sb.push("    mappings:");
        sb.push("\n");
        sb.push("    - type: from_entity");
        sb.push("\n");
        sb.push("      entity: " + this.name);
        return sb.join("");
    }
}
