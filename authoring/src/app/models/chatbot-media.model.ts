import {MediaContent} from "./media-content.model";

export type MediaType ='IMAGE' | 'YOUTUBE_VIDEO' | 'VIMEO_VIDEO'

export interface ChatbotMedia {
    id?: string;
    chatbotId: string;
    name: string;
    mediaType: MediaType;
    mediaContent: MediaContent;
}
