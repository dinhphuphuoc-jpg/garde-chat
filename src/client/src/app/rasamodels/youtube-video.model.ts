export class YoutubeVideo {

    private _videoId: string | undefined;
    private _text: string | undefined;
    private _allowFastForward: boolean | undefined;
    private _mustWatchUntilEnd: boolean | undefined;


    constructor() {
    }

    get videoId(): string | undefined {
        return this._videoId;
    }

    set videoId(value: string | undefined) {
        this._videoId = value;
    }


    get text(): string | undefined {
        return this._text;
    }

    set text(value: string | undefined) {
        this._text = value;
    }

    get allowFastForward(): boolean | undefined {
        return this._allowFastForward;
    }


    set allowFastForward(value: boolean | undefined) {
        this._allowFastForward = value;
    }


    get mustWatchUntilEnd(): boolean | undefined {
        return this._mustWatchUntilEnd;
    }

    set mustWatchUntilEnd(value: boolean | undefined) {
        this._mustWatchUntilEnd = value;
    }

    toYaml(): string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("        youtubeVideo:");
        sb.push("\n");
        sb.push("          videoId: " + this.videoId);
        sb.push("\n");
        sb.push("          text: " + this.text);
        sb.push("\n");
        sb.push("          allowFastForward: " + this.allowFastForward);
        sb.push("\n");
        sb.push("          mustWatchUtilEnd: " + this.mustWatchUntilEnd);
        return sb.join("");

    }

}
