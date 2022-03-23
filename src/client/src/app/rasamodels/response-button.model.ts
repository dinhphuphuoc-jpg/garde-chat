export class ResponseButton {

    private _title: string | undefined;
    private _payload: string | undefined;

    constructor() {
    }

    get title(): string | undefined {
        return this._title;
    }

    set title(value: string | undefined) {
        this._title = value;
    }

    get payload(): string | undefined {
        return this._payload;
    }

    set payload(value: string | undefined) {
        this._payload = value;
    }

    toYaml(): string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("    - title: " + this.title);
        sb.push("\n");
        sb.push("      payload: " + this.payload);
        return sb.join("");

    }

}
