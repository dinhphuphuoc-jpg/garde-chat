import {YoutubeVideo} from "./youtube-video.model";
import {AlternateLanguageEntry} from "./alternate-language-entry.model";


export class Utterance {
    id: string | undefined;
    utteranceText: string | undefined;
    alternateLanguageArray?: AlternateLanguageEntry[];
    mediaId: string | undefined;
    utteranceImage: string | undefined;
    utteranceYoutubeVideo: YoutubeVideo | undefined;
    profile?: string;

    constructor() {
    }
}
