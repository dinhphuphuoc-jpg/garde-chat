import { Injectable } from '@angular/core';
import {NodeTransition} from "../models/node-transition.model";
import {ChatNode} from "../models/chat-node.model";


@Injectable({
  providedIn: 'root'
})
@Injectable()
export class AuthoringUtilsService {
  constructor() {
  }

  getChatNodeFromJson(jsonString: string): ChatNode {
    let obj = JSON.parse(jsonString);
    obj.constructor = ChatNode;
    obj.addMatchingExample = ChatNode.prototype.addMatchingExample;
    obj.addText = ChatNode.prototype.addText;
    obj.addSlotDataEntry = ChatNode.prototype.addSlotDataEntry;
    return obj;
  }

  getNodeTransitionFromJson(jsonString: string): NodeTransition|null {
    if (!jsonString) return null;
    let obj = JSON.parse(jsonString);
    obj.constructor = NodeTransition;
    return obj;
  }


  getJsonStringFromChatnode(chatnode: ChatNode) : string {
    let stringfyed = JSON.stringify(chatnode);
    return stringfyed;
  }

  getJsonStringFromNodeTransition(nodeTransition: NodeTransition) : string {
    return JSON.stringify(nodeTransition);
  }

  getFlagIconBasedOnLanguage(languageCode: string): string {
    let icon: string = '';
    switch (languageCode) {
      case 'en':
        icon = 'usFlag';
        break;
      case 'fr':
        icon = 'franceFlag';
        break;
      case 'es':
        icon = 'spainFlag';
        break;
      case 'pt':
        icon = 'brazilFlag';
        break;
    }
    return icon;
  }




}