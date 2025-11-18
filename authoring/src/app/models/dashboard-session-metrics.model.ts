export type TimeInterval = 'daily' | 'weekly' | 'monthly';

export interface DashboardSessionMetrics {
    dateLabel: string;          // Date display label
    dateLabelMs: number;        // Milliseconds for the date
    timeInterval: TimeInterval;
    totalSessions: number;
}

