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
  showFiller: boolean = false;
  drawerOpened: boolean = true;
  graphContent: string | undefined;



  constructor(private localStorageService: LocalStorageService,
              private chatbotService: ChatbotService,
              private rasaModelBuilder: RasaModelBuilderService,
              private dialog: MatDialog) { }

  ngOnInit(): void {
  }


  get container() {
    return this.containerElementRef.nativeElement;
  }
  get tbContainer() {
    return this.toolbarElementRef.nativeElement;
  }

  ngAfterViewInit(): void {
    this.chatbotService.getBots().subscribe( data => {
      let botarray: Chatbot[] = (data as Chatbot[]);
      let highestId = this.getHighestId(botarray);

      this.chatbot = botarray.find( cb => cb.id == highestId )

      let chatbotContent: string|undefined = this.chatbot?.content;
      this.loadGraphEditor();
      if (chatbotContent) {
        this.loadGraphXml(chatbotContent);
      }
    });
  }

  openDialog(): void {
    const dialogRef = this.dialog.open(DialogChatbotNameComponent, {
      width: '250px',
      data: this.chatbot,
    });

    dialogRef.afterClosed().subscribe(result => {
      console.log('The dialog was closed');
      this.chatbot.title = result;
      alert(result);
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

  getHighestId(bots: Chatbot[]): number {
    // let highNumber: number = 0;
    // for (let i = 0; i < bots.length; i++) {
    //
    //   if (bots[i].id  > highNumber) {
    //     highNumber = bots[i].id;
    //   }
    // }
    // return highNumber;
    return 16;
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
        console.log('Vertex was clicked');
      } else {
        this.selectedNode = null;
        console.log('Graph was clicked.');
      }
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
      const nodeId = UUID.UUID();
      this.tempUUID = nodeId;
      const helloBlock = this.graph.insertVertex(parent, nodeId, "LOKO,", 20, 10, 80, 30);
      // const worldBlock = this.graph.insertVertex(parent, '', "PLANETA!", 200, 150, 80, 30);
      // this.graph.insertEdge(parent, '', "FROIDS", helloBlock, worldBlock);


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

  saveGraphXml() {
    let encoder = new mxCodec();
    let node = encoder.encode(this.graph.getModel());
    let xmlContent = mxUtils.getPrettyXml(node);
	//mxUtils.popup(xmlContent, true);
//    this.localStorageService.setItem("graphbot", xmlContent);

    let listOfChatNodes: ChatNode[] = [];
    let listOfNodeTransitions: NodeTransition[] = [];




    console.log( "Vertices");
    let vertices: [] = this.graph.getChildVertices()
    console.log( vertices);
    // console.log( "Nodes");
    // console.log( this.graph.getChildNodes());
    console.log( "Edges");
    let edges: [] = this.graph.getChildEdges();
    console.log( edges );


    vertices.forEach( v => {
      listOfChatNodes.push(this.buildChatNodeFromVertice(v));
    });

    edges.forEach( e => {
      listOfNodeTransitions.push(this.buildNodeTransitionFromEdge(e));
    });

    if (!this.chatbot.id) {
      this.openDialog();
    }


    this.chatbot.content = btoa(xmlContent);
    this.chatbot.chatNodes = listOfChatNodes;
    this.chatbot.nodeTransitions = listOfNodeTransitions;

    let rasaModelString: string = this.rasaModelBuilder.buildRasaModel(this.chatbot);
    this.isTraining = true;

    this.chatbotService.addBot(this.chatbot).subscribe( data => {
      if (this.chatbot) {
        this.chatbot.id = data;
      }
      // this.chatbotService.trainbot(rasaModelString).subscribe(traindata => {
      //   console.log(data);
      //   console.log(traindata);
      //   let modelFileName: string = traindata.headers.get('filename');
      //   this.chatbotService.loadbotmodel(modelFileName).subscribe(loaddata => {
          this.isTraining = false;
      //     alert('Saved & Trained & model loaded.');
      //   });
      //
      // });

    });

  }

  buildChatNodeFromVertice(vertice: any) : ChatNode {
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
