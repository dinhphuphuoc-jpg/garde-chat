
export class DataSlotOptionPayload {
    dataSlotName: string;
    dataSlotValue: any;

    constructor(dataSlotName: string, dataSlotValue: any) {
        this.dataSlotName = dataSlotName;
        this.dataSlotValue = dataSlotValue;
    }
}
