import {Step} from "./step.model";

export class Story {
    private _story: string | undefined;
    private _steps: Step[] | undefined;
    private _metadataGroup: string | undefined;
    private _inboundCheckpoint: string | undefined;
    private _outboundCheckpoint: string | undefined;

    constructor() {
    }


    get story(): string | undefined {
        return this._story;
    }

    set story(value: string | undefined) {
        this._story = value;
    }

    get steps(): Step[] {
        if (!this._steps) {
            this._steps = [];
        }
        return this._steps;
    }
    
    get metadataGroup(): string | undefined {
        return this._metadataGroup;
    }

    set metadataGroup(value: string | undefined) {
        this._metadataGroup = value;
    }

    get inboundCheckpoint(): string | undefined {
        return this._inboundCheckpoint;
    }

    set inboundCheckpoint(value: string | undefined) {
        this._inboundCheckpoint = value;
    }

    get outboundCheckpoint(): string | undefined {
        return this._outboundCheckpoint;
    }

    set outboundCheckpoint(value: string | undefined) {
        this._outboundCheckpoint = value;
    }

    toYaml() : string {
        let sb: string[] = [];
        sb.push("\n");
        sb.push("- story: " + this.story);
        sb.push("\n");
        sb.push("  steps:");

        if (this.inboundCheckpoint) {
            sb.push("\n");
            sb.push("  - checkpoint: " + this.inboundCheckpoint);
        }

        this.steps.forEach(step => {
            sb.push(step.toYaml());
        });

        if (this.outboundCheckpoint) {
            sb.push("\n");
            sb.push("  - checkpoint: " + this.outboundCheckpoint);
        }

        if (this.metadataGroup && this.metadataGroup.length > 0) {
            sb.push("\n");
            sb.push("  metadata:");
            sb.push("\n");
            sb.push("    group: " +this.metadataGroup);
        }
        return sb.join("");
    }

}
