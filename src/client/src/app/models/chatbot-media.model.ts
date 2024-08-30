import {MediaContent} from "./media-content.model";

export type MediaType ='IMAGE' | 'YOUTUBE_VIDEO' | 'VIMEO_VIDEO'

export interface ChatbotMedia {
    id?: string;
    chatbotId: number;
    name: string;
    mediaType: MediaType;
    mediaContent: MediaContent;
}
