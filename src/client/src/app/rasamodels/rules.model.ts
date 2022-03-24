import {Rule} from "./rule.model";

export class Rules {
    private _version: string = 'version: "3.0"';
    private _rules: Rule[] = [];
    
    constructor() {
    }


    get version(): string {
        return this._version;
    }

    get rules(): Rule[] {
        return this._rules;
    }

    toYaml() : string {
        let sb: string[] = [];
        // sb.push(this.version);

        if (this.rules.length > 0) {
            sb.push("\n");
            sb.push("rules:");
            this.rules.forEach(rule => {
                sb.push(rule.toYaml());
            });
        }
        return sb.join("");
    }
}
