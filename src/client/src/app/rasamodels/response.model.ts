import {ResponseButton} from "./response-button.model";
import {YoutubeVideo} from "./youtube-video.model";

export class Response {
    private _utter: string | undefined;
    private _text: string | undefined;
    private _image: string | undefined;
    private _youtubeVideo: YoutubeVideo | undefined;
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

    get image(): string | undefined {
        return this._image;
    }

    set image(value: string | undefined) {
        this._image = value;
    }

    get youtubeVideo(): YoutubeVideo | undefined {
        return this._youtubeVideo;
    }

    set youtubeVideo(value: YoutubeVideo | undefined) {
        this._youtubeVideo = value;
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

        if (this.youtubeVideo) {
            sb.push("\n");
            sb.push("  - custom:" );
            sb.push(this.youtubeVideo.toYaml())
        } else {
            sb.push("\n");
            sb.push("  - text: > ");
            sb.push("\n");
            sb.push("      " + this.text);
            if (this.image) {
                sb.push("\n");
                sb.push("    image: " + this.image);
            }
            if (this.buttons.length > 0) {
                sb.push("\n");
                sb.push("    buttons:");
                this.buttons.forEach(button => sb.push(button.toYaml()));
            }
        }
        return sb.join("");
    }
}
