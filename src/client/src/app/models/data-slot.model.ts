
export enum DataType {
    BOOLEAN,
    TEXT,
    NUMERIC,
}

export interface DataSlot {
    name: string
    dataType: DataType
}

