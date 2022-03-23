import {Step} from "./step.model";

export class Rule {
    private _rule: string | undefined;
    private _steps: Step[] | undefined;
    
    constructor() {
    }

    get rule(): string | undefined {
        return this._rule;
    }

    set rule(value: string | undefined) {
        this._rule = value;
    }

    get steps(): Step[]  {
        if (!this._steps) {
            this._steps = []
        }
        return this._steps;
    }

    toYaml() : string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("- rule: " + this.rule);
        sb.push("\n");
        sb.push("  steps:");

        this.steps.forEach(step => {
            sb.push(step.toYaml());
        });
        return sb.join("");
    }
}
