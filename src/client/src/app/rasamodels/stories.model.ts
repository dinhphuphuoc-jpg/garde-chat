import {Story} from "./story.model";

export class Stories {
    private _stories: Story[] | undefined;

    constructor() {
    }


    get stories(): Story[] {
        if (!this._stories)
            this._stories = [];
        return this._stories;
    }

    toYaml() : string {
        let sb: string[] = [];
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