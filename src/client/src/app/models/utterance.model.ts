import {YoutubeVideo} from "./youtube-video.model";

export class Utterance {
    id: string | undefined;
    utteranceText: string | undefined;
    utteranceImage: string | undefined;
    utteranceYoutubeVideo: YoutubeVideo | undefined;

    constructor() {
    }
}
