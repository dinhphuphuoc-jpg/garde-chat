export class Step {
    private _intent: string | undefined;
    private _action: string | undefined;
    
    private constructor() {
    }


    get intent(): string | undefined {
        return this._intent;
    }

    set intent(value: string | undefined) {
        this._intent = value;
    }

    get action(): string | undefined {
        return this._action;
    }

    set action(value: string | undefined) {
        this._action = value;
    }

    static buildIntent(intent: string) : Step {
        let step: Step = new Step();
        step.intent = intent;
        return step;
    }

    static buildAction(action: string) : Step {
        let step: Step = new Step();
        step.action = action;
        return step;
    }

    toYaml() : string {
        let sb: string[] = [];
        sb.push("\n");
        if (this.intent) {
            sb.push("  - intent: " + this.intent);
        } else if (this.action) {
            sb.push("  - action: " + this.action);
        }
        return sb.join("");
    }
}
