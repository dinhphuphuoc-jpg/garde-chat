import {ResponseButton} from "./response-button.model";
import {YoutubeVideo} from "./youtube-video.model";
import {AlternateLanguageEntry} from "../models/alternate-language-entry.model";
import {ChatbotMedia} from "../models/chatbot-media.model";
import {AlternateLanguageMediaContent} from "../models/alternate-language-media-content.model";

export class Response {
    private _utter: string | undefined;
    private _text: string | undefined;
    private _profile: string | undefined;
    private _chatbotMedia: ChatbotMedia | undefined;
    private _alternateLanguageArray: AlternateLanguageEntry[] | undefined;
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

    get profile(): string | undefined {
        return this._profile;
    }

    set profile(value: string | undefined) {
        this._profile = value;
    }

    get chatbotMedia(): ChatbotMedia | undefined {
        return this._chatbotMedia;
    }

    set chatbotMedia(value: ChatbotMedia | undefined) {
        this._chatbotMedia = value;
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

    get buttons(): ResponseButton[]  {
        if (!this._buttons) {
            this._buttons = [];
        }
        return this._buttons;
    }

    getMediaContentByLanguage(languageCode: string): string {
        if (!this.chatbotMedia) {
            return '';
        }
        let alternateLangMediaContent: AlternateLanguageMediaContent | undefined = this.chatbotMedia.mediaContent.alternateLanguageMediaContentList.find(value => value.language === languageCode );
        if (alternateLangMediaContent) {
            return alternateLangMediaContent.content;
        }
        return this.chatbotMedia.mediaContent.defaultContent;
    }

    buildYoutubeVideoObject(text: string, videoId: string): YoutubeVideo {
        let newYoutubeVideoObj: YoutubeVideo = new YoutubeVideo();
        newYoutubeVideoObj.videoId = videoId;
        newYoutubeVideoObj.text = text;
        newYoutubeVideoObj.allowFastForward = false;
        newYoutubeVideoObj.mustWatchUntilEnd = true;
        return newYoutubeVideoObj;
    }

    toYaml() : string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("  "+this.utter+":");

        if (this.chatbotMedia?.mediaType === "YOUTUBE_VIDEO") {
            sb.push("\n");

            this.alternateLanguageArray?.forEach( (altLanguage) => {
                let alternateLanguageYoutubeVideo: YoutubeVideo = this.buildYoutubeVideoObject(altLanguage.value, this.getMediaContentByLanguage(altLanguage.code));

                this.buildConditionYaml(sb, altLanguage.code);
                sb.push("\n");
                sb.push("      custom: ");
                sb.push(alternateLanguageYoutubeVideo.toYaml())
                sb.push("\n");

            });
            sb.push("    - custom:" );
            let defaultYoutubeVideo: YoutubeVideo = this.buildYoutubeVideoObject(this.text ? this.text : '', this.chatbotMedia.mediaContent.defaultContent);
            sb.push(defaultYoutubeVideo.toYaml())

        } else if (this.profile && this.profile.length > 0) {

            //add text for alternate languages if any
            if (this.alternateLanguageArray && this.alternateLanguageArray.length > 0) {
                this.alternateLanguageArray.forEach( (altLanguage) => {
                    this.buildConditionYaml(sb, altLanguage.code)
                    sb.push("\n");
                    sb.push("      custom: ");
                    sb.push("\n");
                    sb.push("        profileText: ");
                    sb.push("\n");
                    sb.push("          text: >");
                    sb.push("\n");
                    sb.push("            " + altLanguage.value);
                    sb.push("\n");
                    sb.push("          profile: "+ this.profile);

                    if (this.chatbotMedia?.mediaType === "IMAGE") {
                        sb.push("\n");
                        sb.push("          image: " + "/media/" + this.chatbotMedia.chatbotId + "/" + this.chatbotMedia.name + "?language=" + altLanguage.code);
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
            sb.push("    - custom: ");
            sb.push("\n");
            sb.push("        profileText: ");
            sb.push("\n");
            sb.push("          text: >");
            sb.push("\n");
            sb.push("            " + this.text);
            sb.push("\n");
            sb.push("          profile: "+ this.profile);



            if (this.chatbotMedia?.mediaType === "IMAGE") {
                sb.push("\n");
                sb.push("          image: " + "/media/" + this.chatbotMedia.chatbotId + "/" + this.chatbotMedia.name);
            }
            if (this.buttons.length > 0) {
                sb.push("\n");
                sb.push("        buttons:");
                this.buttons.forEach(button => {
                    if (button.language === 'default' || button.language === undefined)
                        sb.push(button.toYamlExtraSpace("  "));
                });
            }

        } else {
            //add text for alternate languages if any
            if (this.alternateLanguageArray && this.alternateLanguageArray.length > 0) {
                this.alternateLanguageArray.forEach( (altLanguage) => {
                    this.buildConditionYaml(sb, altLanguage.code);
                    sb.push("      text: > ");
                    sb.push("\n");
                    sb.push("        " + altLanguage.value);
                    if (this.chatbotMedia?.mediaType === "IMAGE") {
                        sb.push("\n");
                        sb.push("      image: " + "/media/" + this.chatbotMedia.chatbotId + "/" + this.chatbotMedia.name + "?language=" + altLanguage.code);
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
            if (this.chatbotMedia?.mediaType === "IMAGE") {
                sb.push("\n");
                // sb.push("      image: " + this.chatbotMedia.mediaContent.defaultContent);
                sb.push("      image: " + "/media/" + this.chatbotMedia.chatbotId + "/" + this.chatbotMedia.name);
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

    buildConditionYaml (sb: String[], languageCode: string) {
        sb.push("\n");
        sb.push("    - condition:");
        sb.push("\n");
        sb.push("      - type: slot");
        sb.push("\n");
        sb.push("        name: language");
        sb.push("\n");
        sb.push("        value: " + languageCode);
        sb.push("\n");
    }
}
