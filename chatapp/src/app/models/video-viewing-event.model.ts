export interface VideoViewingEvent {
    chatbotSessionId: string;
    videoId: string;
    videoTimeInSecondsAtEvent: number;
    eventType: 'buffering'|'cued'|'ended'|'paused'|'playing'|'unstarted';
}