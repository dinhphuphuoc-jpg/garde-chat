import {ResponseButton} from "./response-button.model";

export class Response {
    private _utter: string | undefined;
    private _text: string | undefined;
    private _buttons: ResponseButton[] | undefined;
    
    constructor() {
    }
    
    get utter(): string | undefined {
        return this._utter;
    }

    set utter(value: string | undefined) {
        this._utter = value;
    }

    get text(): string | undefined {
        return this._text;
    }

    set text(value: string | undefined) {
        this._text = value;
    }

    get buttons(): ResponseButton[]  {
        if (!this._buttons) {
            this._buttons = [];
        }
        return this._buttons;
    }

    toYaml() : string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("  "+this.utter+":");
        sb.push("\n");
        sb.push("  - text: > " );
        sb.push("\n");
        sb.push("      " + this.text );
        if (this.buttons.length > 0) {
            sb.push("\n");
            sb.push("    buttons:" );
            this.buttons.forEach( button => sb.push(button.toYaml()));
        }
        return sb.join("");
    }
}
