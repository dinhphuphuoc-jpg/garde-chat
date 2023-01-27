import {ResponseButton} from "./response-button.model";
import {YoutubeVideo} from "./youtube-video.model";
import {AlternateLanguageEntry} from "../models/alternate-language-entry.model";

export class Response {
    private _utter: string | undefined;
    private _text: string | undefined;
    private _image: string | undefined;
    private _alternateLanguageArray: AlternateLanguageEntry[] | undefined;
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


    get alternateLanguageArray(): AlternateLanguageEntry[] | undefined {
        if (!this._alternateLanguageArray) {
            this._alternateLanguageArray = [];
        }
        return this._alternateLanguageArray;
    }

    set alternateLanguageArray(value: AlternateLanguageEntry[] | undefined) {
        this._alternateLanguageArray = value;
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
            sb.push("    - custom:" );
            sb.push(this.youtubeVideo.toYaml())
        } else {
            //add text for alternate languages if any
            if (this.alternateLanguageArray && this.alternateLanguageArray.length > 0) {
                this.alternateLanguageArray.forEach( (altLanguage) => {
                    sb.push("\n");
                    sb.push("    - condition:");
                    sb.push("\n");
                    sb.push("      - type: slot");
                    sb.push("\n");
                    sb.push("        name: language");
                    sb.push("\n");
                    sb.push("        value: " + altLanguage.code);
                    sb.push("\n");
                    sb.push("      text: > ");
                    sb.push("\n");
                    sb.push("        " + altLanguage.value);
                    if (this.image) {
                        sb.push("\n");
                        sb.push("      image: " + this.image);
                    }

                    sb.push("\n");
                    sb.push("      buttons:");
                    this.buttons.forEach( (btn) => {
                       if (btn.language === altLanguage.code) {
                           sb.push(btn.toYaml());
                       }
                    });

                } );
            }

            sb.push("\n");
            sb.push("    - text: > ");
            sb.push("\n");
            sb.push("        " + this.text);
            if (this.image) {
                sb.push("\n");
                sb.push("      image: " + this.image);
            }
            if (this.buttons.length > 0) {
                sb.push("\n");
                sb.push("      buttons:");
                this.buttons.forEach(button => {
                    if (button.language === 'default' || button.language === undefined)
                        sb.push(button.toYaml());
                });
            }
        }
        return sb.join("");
    }
}
