export class Intent {
    private _intent: string | undefined;
    private _examples: string [] | undefined;

    constructor() {
    }
    
    get intent(): string | undefined {
        return this._intent;
    }

    set intent(value: string | undefined) {
        this._intent = value;
    }

    get examples(): string[]  {
        if (!this._examples)
            this._examples = [];
        return this._examples;
    }

    public toYaml() : string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("- intent: " + this.intent);
        if (this.examples.length > 0) {
            sb.push("\n  examples: |");
            this.examples.forEach(example=>{
                sb.push("\n    - " + example);
            });
        }
        return sb.join("");
    }
}
