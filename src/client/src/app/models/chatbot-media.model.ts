import {MediaContent} from "./media-content.model";

export type MediaType = 'VIDEO' | 'IMAGE' | 'YOUTUBE_VIDEO'

export interface ChatbotMedia {
    id?: string;
    chatbotId: number;
    label: string;
    mediaType: MediaType;
    mediaContent: MediaContent;
}
