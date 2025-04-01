export type DataType = 'BOOLEAN' | 'TEXT' | 'NUMERIC'

export interface DataSlot {
    name: string;
    dataType: DataType;
    initialValue: any;
    description: string;
}

