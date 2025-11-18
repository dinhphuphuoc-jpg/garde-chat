export interface DashboardSessionData {
    chatbot_session_id: string;
    label: string;
    is_anonymous: boolean;
    chatbot_display_name: string;
    create_ts: number;
    finish_by?: number;
    finish_ts?: number;
    initial_intent?: string;
    last_iteraction_ts?: number;
    persist_sftp_when_closed: boolean;
    profile?: string;
    start_by?: number;
    start_ts?: number;
    status: string;
    status_reason?: string;
    user_display_name?: string;
    chatbot_id: string;
    callback?: string;
    data_slots_json?: string;
    transcript_json?: string;
    delivery_type?: string;
}
