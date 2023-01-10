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

  getNodeTransitionFromJson(jsonString: string): NodeTransition {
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



}