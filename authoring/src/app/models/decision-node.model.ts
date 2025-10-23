import { v4 as uuidv4 } from 'uuid';

export class DecisionNode {
    id: string;
    uuid: string;
    label: string;

    constructor() {
        this.id = '';
        this.uuid = uuidv4();
        this.label = 'DECISION NODE';
    }

    toString(): string{
        return this.label;
    }

}
