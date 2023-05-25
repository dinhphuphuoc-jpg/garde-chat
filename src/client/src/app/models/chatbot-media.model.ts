import {MediaContent} from "./media-content.model";

export type MediaType = 'VIDEO' | 'IMAGE' | 'YOUTUBE_VIDEO'

export interface ChatbotMedia {
    id?: string;
    chatbotId: number;
    name: string;
    mediaType: MediaType;
    mediaContent: MediaContent;
}
