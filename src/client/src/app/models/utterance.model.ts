import {YoutubeVideo} from "./youtube-video.model";
import {AlternateLanguageEntry} from "./alternate-language-entry.model";


export class Utterance {
    id: string | undefined;
    utteranceText: string | undefined;
    alternateLanguageArray?: AlternateLanguageEntry[];
    mediaName: string | undefined;
    profile?: string;
    userPause?: boolean;

    constructor() {
    }
}
