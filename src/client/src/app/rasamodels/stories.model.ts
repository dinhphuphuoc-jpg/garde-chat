import {Story} from "./story.model";

export class Stories {
    private _version: string = 'version: "3.0"';
    private _stories: Story[] | undefined;

    constructor() {
    }

    get version(): string {
        return this._version;
    }

    get stories(): Story[] {
        if (!this._stories)
            this._stories = [];
        return this._stories;
    }

    toYaml() : string {
        let sb: string[] = [];
        // sb.push(this.version);
        if (this.stories.length > 0) {
            sb.push("\n");
            sb.push("stories:");
            this.stories.forEach(story => {
                sb.push(story.toYaml());
            });
        }
        return sb.join("");
    }
}