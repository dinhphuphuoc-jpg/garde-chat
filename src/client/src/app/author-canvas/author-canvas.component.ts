import { XmlParser } from '@angular/compiler';
import { AfterViewInit, Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { UUID } from 'angular2-uuid';
import { LocalStorageService } from '../local-storage.service';
import {ChatbotService} from "../service/chatbot.service";
import {Chatbot} from "../models/chatbot.model";
import {ChatNode} from "../models/chat-node.model";
import {NodeTransition} from "../models/node-transition.model";
import {RasaModelBuilderService} from "../service/rasa-model-builder.service";
import {DialogChatbotNameComponent} from "../dialog-chatbot-name/dialog-chatbot-name.component";
import {MatDialog} from "@angular/material/dialog";
import {DialogEditChatnodeComponent} from "../dialog-edit-chatnode/dialog-edit-chatnode.component";

declare var mxEvent: any;
declare var mxGraph: any;
declare var mxRubberband: any;
declare var mxKeyHandler: any;
declare var mxUtils: any;
declare var mxCodec: any;
declare var mxGeometry: any;
declare var mxCell: any;
declare var mxToolbar: any;
declare var mxConnectionHandler: any;
declare var mxObjectCodec: any
declare var mxCodecRegistry: any
declare var mxImage: any;



@Component({
  selector: 'app-author-canvas',
  templateUrl: './author-canvas.component.html',
  styleUrls: ['./author-canvas.component.scss']
})
export class AuthorCanvasComponent implements OnInit, AfterViewInit {
  @ViewChild("graphContainer") containerElementRef: ElementRef | any;
  @ViewChild("toolbarContainer") toolbarElementRef: ElementRef | any;
  graph: any;
  tempUUID: string | any;
  selectedNode: any;
  isTraining: boolean = false
  chatbot: Chatbot | any;
  chatbotModified: boolean = false;
  showFiller: boolean = false;
  drawerOpened: boolean = true;
  graphContent: string | undefined;
  chatbotList: Chatbot[] | undefined;


  constructor(private localStorageService: LocalStorageService,
              private chatbotService: ChatbotService,
              private rasaModelBuilder: RasaModelBuilderService,
              private dialog: MatDialog) { }

  ngOnInit(): void {
    this.updateListAvailableBots();
  }

  updateListAvailableBots() {
    this.chatbotService.getBots().subscribe(chatbots => {
      this.chatbotList = chatbots;
    });
  }

  get container() {
    return this.containerElementRef.nativeElement;
  }
  get tbContainer() {
    return this.toolbarElementRef.nativeElement;
  }

  /*When we save a bot, if the bot is new we show a dialog asking for the bot title. Then save*/
  saveBot(bShouldTrainBot: boolean) {
    if (!this.chatbot.id) { //no id yet, we ask for a title.
      this.openRenameChatbotDialog();
      //todo: address when users hit cancel
    }

    let encoder = new mxCodec();
    let node = encoder.encode(this.graph.getModel());
    let xmlContent = mxUtils.getPrettyXml(node);
    mxUtils.popup(xmlContent, true);
    //this.localStorageService.setItem("graphbot", xmlContent);

    let listOfChatNodes: ChatNode[] = [];
    let listOfNodeTransitions: NodeTransition[] = [];

    console.log("Vertices");
    let vertices: any[] = this.graph.getChildVertices()
    console.log(vertices);
    // console.log( "Nodes");
    // console.log( this.graph.getChildNodes());
    console.log("Edges");
    let edges: [] = this.graph.getChildEdges();
    console.log(edges);

    vertices.forEach(v => {
      if (v.chatnode) {
        listOfChatNodes.push(this.getChatNodeFromJson(v.chatnode));
      } else {
        listOfChatNodes.push(this.buildChatNodeFromVertice(v));
      }
    });

    edges.forEach(e => {
      listOfNodeTransitions.push(this.buildNodeTransitionFromEdge(e));
    });

    this.chatbot.content = btoa(xmlContent);
    this.chatbot.chatNodes = listOfChatNodes;
    this.chatbot.nodeTransitions = listOfNodeTransitions;

    let rasaModelString: string = this.rasaModelBuilder.buildRasaModel(this.chatbot);

    console.log(rasaModelString);
    if (bShouldTrainBot)
      this.isTraining = true;



    this.chatbotService.addBot(this.chatbot).subscribe(data => {
      if (this.chatbot) {
        this.chatbot.id = data;
      }

      if (bShouldTrainBot) {
        this.chatbotService.trainbot(rasaModelString).subscribe(
          traindata => {
            let modelFileName: string = traindata.headers.get('filename');
            this.chatbotService.loadbotmodel(modelFileName).subscribe(loaddata => {
              this.isTraining = false;
              alert('Saved & Trained & model loaded.');
          });

        },
        error => {
          this.isTraining = false;
          alert('An error occurred when training the bot.');
        }
        );
      }
    });
  }

  renameBot() {
    this.openRenameChatbotDialog();
  }

  openChatbot(cb: Chatbot) {
    this.chatbot = cb;
    let chatbotContent: string|undefined = this.chatbot?.content;
    if (chatbotContent) {
      this.loadGraphXml(chatbotContent);
    }
  }



  ngAfterViewInit(): void {
    this.loadGraphEditor();
    this.clearGraph();
  }

  openRenameChatbotDialog(): void {
    let chatbotTitle: string = this.chatbot.title;
    const dialogRef = this.dialog.open(DialogChatbotNameComponent, {
      data: chatbotTitle,
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        this.chatbot.title = result;
      }

    });
  }

  openEditChatnodeDialog(chatnode: ChatNode): void {
    const dialogRef = this.dialog.open(DialogEditChatnodeComponent, {
      width: '80%',
      data: chatnode,
    });

    dialogRef.afterClosed().subscribe(result => {
      if (result) {
        if (this.selectedNode) {
          this.selectedNode.chatnode = this.getJsonStringFromChatnode(result);
          this.selectedNode.value = result.label;
        }
      }
    });
  }


  newBot() {
    this.clearGraph();
    this.chatbot = {
      chatNodes: [],
      content: '',
      nodeTransitions: [],
      title: 'New Bot'
    }
  }

  loadGraphEditor() {
    // Disables the built-in context menu
    mxEvent.disableContextMenu(this.container);
    // Creates the graph inside the given container
    const graph = new mxGraph(this.container);
    this.graph = graph;
    this.graph.setConnectable(true);
    // Enables rubberband selection
    new mxRubberband(graph);

    mxConnectionHandler.prototype.connectImage = new mxImage('assets/images/connector.gif', 16, 16);

    const toolbar = new mxToolbar(this.tbContainer);

    this.graph.addListener(mxEvent.CLICK, (sender: any, evt: any) => {
      const vertexID = evt.getProperty('cell');
      if (vertexID) {
        this.selectedNode = vertexID;
        if (this.selectedNode.edge) {
          console.log('Edge was clicked');
        }
        if (this.selectedNode.vertex) {
          console.log('VERTEX was clicked');
        }

        console.log(this.selectedNode);
      } else {
        this.selectedNode = null;
        console.log('Graph was clicked.');
      }
    });

    this.graph.addListener(mxEvent.DOUBLE_CLICK, (sender: any, evt: any) => {
      const vertexID = evt.getProperty('cell');
      if (vertexID) {
        this.selectedNode = vertexID;
        if (this.selectedNode.edge) {

        }
        if (this.selectedNode.vertex) {

          //open dialog to edit the chatnode
          if (!(this.selectedNode.chatnode))
            return;
          let jsonChatNode: string = this.selectedNode.chatnode;
          let obj = this.getChatNodeFromJson(jsonChatNode);
          this.openEditChatnodeDialog(obj);
        }
      } else {
        this.selectedNode = null;
        console.log('Graph was DBLclicked.');
      }
      // this.selectedNode = null;
    });





    new mxKeyHandler(graph);
    this.addVertex(graph, toolbar, '/assets/images/rectangle.gif', 100, 40, '');
    this.addVertex(graph, toolbar, '/assets/images/rounded.gif', 100, 40, 'shape=rounded');
    this.addVertex(graph, toolbar, '/assets/images/ellipse.gif', 40, 40, 'shape=ellipse');
    this.addVertex(graph, toolbar, '/assets/images/rhombus.gif', 40, 40, 'shape=rhombus');
    this.addVertex(graph, toolbar, '/assets/images/triangle.gif', 40, 40, 'shape=triangle');
    this.addVertex(graph, toolbar, '/assets/images/cylinder.gif', 40, 40, 'shape=cylinder');
    this.addVertex(graph, toolbar, '/assets/images/actor.gif', 30, 40, 'shape=actor');


    // Gets the default parent for inserting new cells. This
    // is normally the first child of the root (ie. layer 0).
    const parent = graph.getDefaultParent();
    // Adds cells to the model in a single step
    graph.getModel().beginUpdate();
    try {
      const helloBlock = graph.insertVertex(parent, '', "Hello,", 20, 150, 80, 30);
      const worldBlock = graph.insertVertex(parent, '', "World!", 200, 150, 80, 30);
      graph.insertEdge(parent, '', "", helloBlock, worldBlock);
    } finally {
      // Updates the display
      graph.getModel().endUpdate();
    }
  }

  getChatNodeFromJson(jsonString: string): ChatNode {
    // let decodedString: string = atob(jsonString)
    // let obj = JSON.parse(decodedString);

    let obj = JSON.parse(jsonString);
    obj.constructor = ChatNode;
    obj.addMatchingExample = ChatNode.prototype.addMatchingExample;
    obj.addText = ChatNode.prototype.addText;
    return obj;
  }

  getJsonStringFromChatnode(chatnode: ChatNode) : string {
    // let encodedString: string = btoa(JSON.stringify(chatnode));
    // return encodedString;
    return JSON.stringify(chatnode);
  }

  addVertex(graph: any, toolbar: any, icon: any, w: any, h: any, style: any) {
    const vertex = new mxCell(null, new mxGeometry(0, 0, w, h), style);
    vertex.setVertex(true);
    const img = this.addToolbarItem(graph, toolbar, vertex, icon);
    img.enabled = true;
    graph.getSelectionModel().addListener(mxEvent.CHANGE, function () {
      const tmp = graph.isSelectionEmpty();
      mxUtils.setOpacity(img, (tmp) ? 100 : 20);
      img.enabled = tmp;
    });
  }

  addToolbarItem(graph: any, toolbar: any, prototype: any, image: any) {
    // Function that is executed when the image is dropped on
    // the graph. The cell argument points to the cell under
    // the mousepointer if there is one.
    const funct = function (graph: any, evt: any, cell: any, x: any, y: any) {
      graph.stopEditing(false);
      const vertex = graph.getModel().cloneCell(prototype);
      vertex.geometry.x = x;
      vertex.geometry.y = y;
      graph.addCell(vertex);
      graph.setSelectionCell(vertex);
    }

    // Creates the image which is used as the drag icon (preview)
    const img = toolbar.addMode(null, image, function (evt: any, cell: any) {
      const pt = graph.getPointForEvent(evt);
      funct(graph, evt, cell, pt.x, pt.y);
    });

    // Disables dragging if element is disabled. This is a workaround
    // for wrong event order in IE. Following is a dummy listener that
    // is invoked as the last listener in IE.
    mxEvent.addListener(img, 'mousedown', function (evt: any) {
      // do nothing
    });

    // This listener is always called first before any other listener
    // in all browsers.
    mxEvent.addListener(img, 'mousedown', function (evt: any) {
      if (img.enabled == false) {
        mxEvent.consume(evt);
      }
    });
    mxUtils.makeDraggable(img, graph, funct);
    return img;
  }


  addNode() {
    if (!this.graph)
      return;
    const parent = this.graph.getDefaultParent();

    this.graph.getModel().beginUpdate();
    try {
      let cn: ChatNode = new ChatNode();
      cn.label = "New chatnode"

      const newNode = this.graph.insertVertex(parent, cn.id, cn.label, 20, 10, 80, 30);
      newNode.chatnode = this.getJsonStringFromChatnode(cn);

    } finally {
      // Updates the display
      this.graph.getModel().endUpdate();
    }

  }

  addTransition() {
    if (!this.graph)
      return;
    const parent = this.graph.getDefaultParent();

    this.graph.getModel().beginUpdate();
    try {
      const edgeId = UUID.UUID();
      const cells = this.graph.getChildVertices();

      this.graph.insertEdge(parent, edgeId, "FROIDS", cells[0], cells[1]);


    } finally {
      // Updates the display
      this.graph.getModel().endUpdate();
    }

  }

  removeSelected() {
    if (!this.graph)
      return;

    if (!this.selectedNode)
      return;

    this.graph.getModel().beginUpdate();
    try {
      let cellsToRemove:any[] = [];
      cellsToRemove.push(this.selectedNode);
      this.graph.removeCells(cellsToRemove, true);
      this.selectedNode = null;
    } finally {
      // Updates the display
      this.graph.getModel().endUpdate();
    }
  }

  clearGraph() {
    if (!this.graph)
      return;
    this.graph.getModel().beginUpdate();
    try {
      let cellsToRemove:any[] = this.graph.getChildCells();
      cellsToRemove.push(this.selectedNode);
      this.graph.removeCells(cellsToRemove, true);
      this.selectedNode = null;
    } finally {
      // Updates the display
      this.graph.getModel().endUpdate();
    }
  }

  buildChatNodeFromVertice(vertice: any) : ChatNode {
    if (vertice.chatnode) {

      return vertice.value;
    }

    let chatNode: ChatNode = new ChatNode();
    chatNode.id = vertice.id;
    chatNode.addMatchingExample(vertice.value);
    chatNode.addText(vertice.value)
    return chatNode;
  }

  buildNodeTransitionFromEdge(edge: any) : NodeTransition {
    let nodeTransition: NodeTransition = new NodeTransition(edge.value, edge.source.id, edge.target.id);
    return nodeTransition;
  }

  loadGraphXml(chatbotContent: string) {

    let xml =  atob(chatbotContent);  //this.localStorageService.getItem("graphbot");//mxUtils.getTextContent(container);
    let xmlDocument = mxUtils.parseXml(xml);

    let decoder = new mxCodec(xmlDocument);
    let node = xmlDocument.documentElement;
    console.log(node);


    decoder.decode(node, this.graph.getModel());
    // graph.resizeContainer = false;

  }

  viewGraphXml() {
    alert('not yet implemented.');
    // let xml =  mxUtils.getTextContent(container);
    // let xmlDocument = mxUtils.parseXml(xml);
    //
    // let decoder = new mxCodec(xmlDocument);
    // let node = xmlDocument.documentElement;
    //
    // decoder.decode(node, this.graph.getModel());
  }

  selfEdge() {
    if (!this.graph)
      return;
    const parent = this.graph.getDefaultParent();

    this.graph.getModel().beginUpdate();
    try {
      const edgeId = UUID.UUID();
      this.graph.insertEdge(parent, edgeId, "FROIDS", this.selectedNode, this.selectedNode);
    } finally {
      // Updates the display
      this.graph.getModel().endUpdate();
    }


  }  


}
