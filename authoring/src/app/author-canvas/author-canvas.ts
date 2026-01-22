import {AfterViewInit, ChangeDetectorRef, Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {Properties} from "../models/properties.model";
import {environment} from "../../environments/environment";
import {SharedMaterialModule} from '../shared-material.module';
import {FormsModule} from '@angular/forms';
import {CommonModule} from '@angular/common';
import {Chatbot} from '../models/chatbot.model';
import {ChatbotMedia} from '../models/chatbot-media.model';
import {ChatbotAiAssistant} from '../models/chatbot-ai-assistant.model';
import {ChatbotService} from '../service/chatbot-service';
import {LlmModelsService} from '../service/llm-models-service';
import {MatDialog} from '@angular/material/dialog';
import {AuthService} from '../service/auth-service';
import {ActivatedRoute, Router} from '@angular/router';
import {LlmModelDescriptor} from '../models/llm-model-descriptor.model';
import {NodeTransition} from '../models/node-transition.model';
import {DataSlot} from '../models/data-slot.model';
import { v4 as uuidv4 } from 'uuid';
import {ChatNode} from '../models/chat-node.model';
import {ErrorMessage} from '../dialog/error-message/error-message';
import {SessionRegisterModel} from '../models/session-register.model';
import {ChatbotMediaLibraryService} from '../service/chatbot-media-library-service';
import {ChatbotAiAssistantService} from '../service/chatbot-ai-assistant-service';
import {AuthoringUtilsService} from '../service/authoring-utils-service';
import {ChatbotValidationErrors} from '../dialog/chatbot-validation-errors/chatbot-validation-errors';
import {ChatbotProperties} from '../dialog/chatbot-properties/chatbot-properties';
import {CreateDataSlot} from '../dialog/create-data-slot/create-data-slot';
import {EditChatnode} from '../dialog/edit-chatnode/edit-chatnode';
import {EditNodeTransition} from '../dialog/edit-node-transition/edit-node-transition';
import {CanLeaveCanvas} from './can-leave-canvas';
import {MatSliderModule} from '@angular/material/slider';
import {DomSanitizer, SafeResourceUrl, SafeUrl} from '@angular/platform-browser';
import {
  Cell, CellOverlay, Codec,
  ConnectionHandler, EditorToolbar,
  Geometry,
  Graph, GraphCodec, GraphDataModel,
  ImageBox,
  InternalEvent,
  KeyHandler,
  RubberBandHandler,
  xmlUtils,
  DomHelpers, ModelXmlSerializer, ImageShape,
  Rectangle, RhombusShape,
  Perimeter,

} from '@maxgraph/core';
import {SnackbarService} from '../service/snackbar-service';
import {catchError, map} from 'rxjs/operators';
import {of} from 'rxjs';
import {ChatbotTranslation} from '../dialog/chatbot-translation/chatbot-translation';



@Component({
  selector: 'app-author-canvas',
  imports: [SharedMaterialModule, CommonModule, MatSliderModule, FormsModule,/*ChatModule,*/],
  templateUrl: './author-canvas.html',
  styleUrl: './author-canvas.scss'
})
export class AuthorCanvas implements OnInit, AfterViewInit, CanLeaveCanvas {
  @ViewChild("graphContainer") containerElementRef: ElementRef | any;
  @ViewChild("toolbarContainer") toolbarElementRef: ElementRef | any;
  graph!: Graph;
  selectedNode: any;
  chatbot?: Chatbot;
  chatbotModified: boolean = false;
  showFiller: boolean = false;
  drawerOpened: boolean = true;
  demoSessionId?: string;
  environmentApiUrl: string = '';
  displayChatbotWidget: boolean = false;
  demoChatbotUrl?: SafeResourceUrl;

  isSignedin: boolean = false;
  isLoadingMedia: boolean = false;
  isLoadingAiAssistants: boolean = false;
  chatbotMediaList: ChatbotMedia[] = [];
  chatbotAiAssistantList: ChatbotAiAssistant[] = [];
  signedinUser: string = '';
  chatbotId: string = '';
  chatbotEditable: boolean = false;
  supportedModelsMap: Map<string, string> = new Map();
  validationErrors: Map<string, string[]> = new Map();


  constructor(
    private changeDetectorRef: ChangeDetectorRef,
    private chatbotService: ChatbotService,
    private domSanitizer: DomSanitizer,
    private llmModelsService: LlmModelsService,
    private mediaService: ChatbotMediaLibraryService,
    private dialog: MatDialog,
    private authService: AuthService,
    private aiAssistantService: ChatbotAiAssistantService,
    private authoringUtilsService: AuthoringUtilsService,
    private snackbarService: SnackbarService,
    private route: ActivatedRoute, private router: Router) {
  }

  ngOnInit(): void {
    this.environmentApiUrl = environment.apiUrl;
    this.signInCheck();
    this.route.paramMap.subscribe((params: any) => {
      let id = params.get('chatbotId');
      this.chatbotId = id;
      this.initSupportedModelsMap();
      this.loadChatbot();
    })
  }


  initSupportedModelsMap() {

    this.llmModelsService.getAllByChatbot(this.chatbotId).subscribe({

      next: (value: any) => {
        this.supportedModelsMap = new Map();
        let modelDescriptorList = value.models;

        modelDescriptorList.forEach((modelDescriptor: LlmModelDescriptor) => {
          if (modelDescriptor.model.startsWith('nomic-embed')) return;
          this.supportedModelsMap.set(modelDescriptor.model, modelDescriptor.name);
        });
      },
      error: (err: any) => {
        console.log(err);
      },
      complete: () => {
      }
    })
  }


  // our method
  canLeaveCanvas(): boolean {
    if (!!!this.chatbotModified) return true;
    return window.confirm('UNSAVED CHANGES WILL BE LOST!!\n The chatbot content is not saved. Are you sure you wish to proceed.');
  }

  resetEdgesIds() {
    let vertices: any[] = this.graph.getChildVertices()
    let edges: any[] = this.graph.getChildEdges(this.graph.getDefaultParent());
    edges.forEach((edge: any) => {
      if (edge.nodeTransition) {
        let nodeTransitionObj: NodeTransition = JSON.parse(edge.nodeTransition);
        if (nodeTransitionObj.id) {
          edge.id = nodeTransitionObj.id;
        }
      } else {
        edge.id = uuidv4();
        let nodeTransitionObj: NodeTransition = this.buildNodeTransitionFromEdge(edge);
        edge.nodeTransition = JSON.stringify(nodeTransitionObj);
      }

    });
  }

  loadChatbot() {
    this.chatbotService.getBotById(this.chatbotId).subscribe({
      next: (value: any) => {
        this.openChatbot(value);
        this.decorateButtonsAndGraphBasedOnChatbotEditability();
        this.resetEdgesIds();

      },
      error: (err: any) => {
        let errorMessage: string = 'Error loading the chatbot';
        if (err.headers.get('chatbot-error-message')) {
          errorMessage = err.headers.get('chatbot-error-message');
        }
        this.snackbarService.openSnackBar(errorMessage, "error");

        this.router.navigateByUrl("clientManageBots");
      },
      complete: () => {
        this.chatbotModified = false;
      },
    })
    ;

    this.loadChatbotMedia(this.chatbotId);
    this.loadChatbotAiAssistants(this.chatbotId);

  }

  signInCheck() {
    this.isSignedin = this.authService.isUserSignedin();
    this.signedinUser = this.authService.getSignedinUser();

    if (!this.isSignedin) {
      this.router.navigateByUrl('clientsignin');
      return;
    }

  }


  loadChatbotMedia(chatbotId: string) {
    this.isLoadingMedia = true;
    this.mediaService.getChatbotMediaLibrary(chatbotId).subscribe(
      {
        next: (value: any) => {
          this.isLoadingMedia = false;
          this.chatbotMediaList = value;
        },
        error: (e: Error) => {
          console.log('Error happened when trying to load media library for the chatbot. ', e);
        },
        complete: () => {/*do nothing*/
        }
      }
    );
  }


  loadChatbotAiAssistants(chatbotId: string) {
    this.isLoadingAiAssistants = true;
    this.aiAssistantService.getChatbotAiAssistant(chatbotId).subscribe(
      {
        next: (value: any) => {
          this.isLoadingAiAssistants = false;
          this.chatbotAiAssistantList = value;
        },
        error: (e: Error) => {
          console.log('Error happened when trying to load LLM library for the chatbot. ', e);
        },
        complete: () => {/*do nothing*/
        }
      }
    );
  }


  get container() {
    return this.containerElementRef.nativeElement;
  }

  get tbContainer() {
    return this.toolbarElementRef.nativeElement;
  }

  removeSlot(slotName: string) {
    if (!this.chatbot)
      return;
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }


    let indexToRemove: number = -1;
    for (let i = 0; i < this.chatbot.properties.dataSlots.length; i++) {
      let slot: DataSlot = this.chatbot.properties.dataSlots[i];
      if (slot.name === slotName) {
        indexToRemove = i;
        break;
      }
    }


    //TODO:EMERSON before removing, need to check if the slot if being used by any node or transition
    if (indexToRemove >= 0) {
      this.chatbot.properties.dataSlots.splice(indexToRemove, 1);
    }

  }

  populateChatbotNodesAndTransitionsFromGraph() {
    if (!this.chatbot)
      return;

    let encoder = new Codec();
    let node = encoder.encode(this.graph.getDataModel());

    let xmlContent = xmlUtils.getPrettyXml(node);
    let listOfChatNodes: ChatNode[] = [];
    let listOfNodeTransitions: NodeTransition[] = [];

    let vertices: any[] = this.graph.getChildVertices()
    let edges: any[] = this.graph.getChildEdges(this.graph.getDefaultParent());

    vertices.forEach(v => {
      if (v.chatnode) {
        listOfChatNodes.push(this.authoringUtilsService.getChatNodeFromJson(v.chatnode));
      } else {
        listOfChatNodes.push(this.buildChatNodeFromVertice(v));
      }
    });

    edges.forEach(e => {
      let nodeTransition: NodeTransition | null = this.buildNodeTransitionFromEdge(e)
      if (!nodeTransition) return;
      if (e.nodeTransition) {
        let edgeEmbededData: NodeTransition | null = this.authoringUtilsService.getNodeTransitionFromJson(e.nodeTransition);
        if (!edgeEmbededData) return;

        nodeTransition.dataSlot = edgeEmbededData.dataSlot;
        nodeTransition.llmModelDataSlot = edgeEmbededData.llmModelDataSlot;
        nodeTransition.transitionDataSlotOptions = edgeEmbededData.transitionDataSlotOptions;
        nodeTransition.text = edgeEmbededData.text;
        nodeTransition.dataSlotSettingType = edgeEmbededData.dataSlotSettingType;
        nodeTransition.sequence = edgeEmbededData.sequence;
        nodeTransition.alternateLanguageLabelArray = edgeEmbededData.alternateLanguageLabelArray;
        nodeTransition.profile = edgeEmbededData.profile;
        nodeTransition.conditionExpression = edgeEmbededData.conditionExpression;
        nodeTransition.passThroughTransition = edgeEmbededData.passThroughTransition;
      }

      listOfNodeTransitions.push(nodeTransition);
    });

    // this.chatbot.content = btoa(xmlContent);
    this.chatbot.content = xmlContent;
    this.chatbot.chatNodes = listOfChatNodes;
    this.chatbot.nodeTransitions = listOfNodeTransitions;

  }

  toggleEdit() {
    if (!!this.chatbot?.editable) {
      //check in
      if (this.canLeaveCanvas()) {
        this.chatbotService.checkinEdit(this.chatbotId).subscribe({
          next: (data: any) => {
          },
          error: (err: any) => {
            this.showErrorMessage(err);
          },
          complete: () => {
            this.loadChatbot();
          }
        });
      }
    } else {
      //check out
      this.chatbotService.checkoutEdit(this.chatbotId).subscribe({
        next: (data: any) => {
        },
        error: (err: any) => {
          this.showErrorMessage(err);
        },
        complete: () => {
          this.loadChatbot();
        }
      });
    }
  }

  showErrorMessage(err: any) {
    // let errorMessage: string = err.headers.get('chatbot-error-message') ? err.headers.get('chatbot-error-message') :  'An error occurred when checking in/out for editing, possibly you do not have custodianship of this chatbot.';
    const dialogRef = this.dialog.open(ErrorMessage, {
      data: err,
      disableClose: true,
    });
  }

  hideValidationErrorsOverlay() {
    let vertices: any[] = this.graph.getChildVertices()
    let edges: any[] = this.graph.getChildEdges(this.graph.getDefaultParent());
    vertices.forEach(v => {
      this.graph.removeCellOverlays(v);
    });
    edges.forEach(e => {
      this.graph.removeCellOverlays(e);
    });
  }

  private transformObjectToMap = (obj: Record<string, any>): Map<string, string[]> => {
    const resultMap = new Map<string, string[]>();

    for (const [key, value] of Object.entries(obj)) {
      if (typeof value === "string") {
        resultMap.set(key, [value]); // Wrap a string in an array
      } else if (Array.isArray(value)) {
        resultMap.set(key, value.map(String)); // Ensure all items in the array are strings
      } else if (!value) {
        resultMap.set(key, []); // Handle null or undefined values as empty arrays
      } else {
        resultMap.set(key, [String(value)]); // Handle other types
      }
    }

    return resultMap;
  };


  showValidationErrorsOverlay() {
    let vertices: any[] = this.graph.getChildVertices()
    let edges: any[] = this.graph.getChildEdges(this.graph.getDefaultParent());


    // this.graph.getModel().beginUpdate();

    vertices.forEach(v => {
      if (!this.validationErrors.has(v.id)) return;
      this.addErrorOverlay(v);
    });

    edges.forEach(edge => {

      let jsonNodeTransition: string = edge.nodeTransition;
      let nodeTransition: NodeTransition | null = this.authoringUtilsService.getNodeTransitionFromJson(jsonNodeTransition);
      if (!nodeTransition) return;

      if (!this.validationErrors.has(nodeTransition.id)) return;
      this.addErrorOverlay(edge);
    });

  }

  addErrorOverlay(cell: any) {
    let errorsArray: string[] | undefined = this.validationErrors.get(cell.id);
    let errors = errorsArray?.join("|");
    let overlay = new CellOverlay(
      new ImageBox(`${environment.apiUrl}` + '/assets/images/overlays/error.png', 16, 16),
      errors);
    overlay.addListener(InternalEvent.CLICK, (sender: any, evt2: any) => {
      this.showErrorMessage(errors);
    });

    this.graph.addCellOverlay(cell, overlay);
  }

  /*When we save a bot, if the bot is new we show a dialog asking for the bot title. Then save*/
  saveBot() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    this.endChatWithBotClick();
    this.createDataSlotsIfNecessary();
    if (!this.chatbot)
      return;
    this.removeStrayTransitions();

    this.populateChatbotNodesAndTransitionsFromGraph();
    this.hideValidationErrorsOverlay();

    this.chatbotService.saveBot(this.chatbot).subscribe({
      next: (data: any) => {
        if (this.chatbot) {
          this.chatbot.id = data;
        }
        this.chatbotModified = false;


      },
      error: (err: any) => {
        let errorMessage: string = err.headers.get('chatbot-error-message') ? err.headers.get('chatbot-error-message') : 'An error occurred when saving the bot, possibly you do not have custodianship of this chatbot.';
        if (err.error) {
          const dialogRef = this.dialog.open(ChatbotValidationErrors, {
            data: err.error,
            disableClose: true,
          });
          this.validationErrors = this.transformObjectToMap(err.error);
          this.showValidationErrorsOverlay();
        } else {
          this.showErrorMessage(errorMessage);
        }
        // this.loadChatbot();
      },
      complete: () => {
        this.loadChatbot();

      }
    });
  }

  openChatbot(cb: Chatbot) {
    this.chatbot = cb;
    this.createDataSlotsIfNecessary();
    this.normalizeChatbotProperties(this.chatbot);

    let chatbotContent: string | undefined = this.chatbot?.content;
    if (chatbotContent) {
      this.loadGraphXml(chatbotContent);
    }
  }

  createDataSlotsIfNecessary() {
    //we always check if there's a need to add a language slot and LLM slot
    if (!this.chatbot) return;
    if (!this.chatbot.properties.dataSlots) {
      this.chatbot.properties.dataSlots = [];
    }

    if (!this.chatbot.properties.dataSlots.find((ds) => ds.name === 'language')) {
      let languageDataSlot: DataSlot = {
        name: 'language',
        dataType: "TEXT",
        initialValue: undefined,
        description: "The langauge of the user's input. Accepted types are ES, PT and FR."
      };
      this.chatbot.properties.dataSlots.push(languageDataSlot);
    }

    if (!this.chatbot.properties.dataSlots.find((ds) => ds.name === 'openchattext')) {
      let openChatTextDataSlot: DataSlot = {
        name: 'openchattext',
        dataType: "TEXT",
        initialValue: undefined,
        description: ""
      };
      this.chatbot.properties.dataSlots.push(openChatTextDataSlot);
    }

    if (!this.chatbot.properties.dataSlots.find((ds) => ds.name === 'llm_utterance_reference')) {
      let llmUtteranceSlotReferenceTextDataSlot: DataSlot = {
        name: 'llm_utterance_reference',
        dataType: "TEXT",
        initialValue: undefined,
        description: "",
      };
      this.chatbot.properties.dataSlots.push(llmUtteranceSlotReferenceTextDataSlot);
    }

  }


  openDialogBotProperties() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    this.populateChatbotNodesAndTransitionsFromGraph();

    //open dialog here to populate session register dada
    const dialogRef = this.dialog.open(ChatbotProperties, {
      width: '80%',
      data: {
        chatbot: this.chatbot
      },
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (result) {
        this.chatbotModified = true;
      } else {
        // console.log('user clicked cancel');
      }
    });
  }

  getCheckoutInfo(): string {
    return this.chatbot?.editCheckoutInfo ?? "";
  }


  initializeDemoChatSession() {
    this.endChatWithBotClick();
    if (!this.chatbot)
      return;
    let initData: any = {};
    this.chatbot.properties.dataSlots.forEach((slot: DataSlot) => {
      switch (slot.dataType) {
        case "BOOLEAN":
          initData[slot.name] = this.convertToBoolean(slot.initialValue);
          break;
        case "NUMERIC":
          initData[slot.name] = Number(slot.initialValue);
          break;
        default:
          initData[slot.name] = slot.initialValue;
          break;
      }
      // initData[slot.name] = slot.initialValue;
    });
    let data =
      {
        chatbotId: this.chatbot.urlId,
        sessionId: 'demo',
        initialData: initData,
        startBy: null,
        finishBy: null,
        initialIntent: this.chatbot.properties.initialSession.initialIntent,
        chatbotDisplayAvatar: this.chatbot.properties.initialSession.chatbotDisplayAvatar,
        userDisplayAvatar: this.chatbot.properties.initialSession.userDisplayAvatar,
        chatbotDisplayName: this.chatbot.properties.initialSession.chatbotDisplayName,
        userDisplayName: this.chatbot.properties.initialSession.userDisplayName,
        profile: this.chatbot.properties.initialSession.profile,
        allowMappedTransitionInput: this.chatbot.properties.initialSession.allowMappedTransitionInput,
        offerMappedTransitionsInputUtterance: this.chatbot.properties.initialSession.offerMappedTransitionsInputUtterance,
        callbackUrl: 'http://localhost:8080/ubot/callback/test'
      }

    try {
      this.chatbotService.registerSession(data).subscribe((result: any) => {
          this.demoSessionId = result.sessionId;
          this.demoChatbotUrl = this.computeDemoChatbotUrl(result.sessionId);
          this.displayChatbotWidget = true;
        }
      );
    } catch (err) {
      this.endChatWithBotClick();
      alert(err);
    }
  }

  private computeDemoChatbotUrl(sessionId: string): SafeResourceUrl {
    let urlComputed = '';

    if (environment.apiUrl.length > 0) {
      urlComputed = '/ubot/chatapp/' + sessionId;
    } else {
      urlComputed = `http://localhost:4201/` + sessionId;
    }

    return this.domSanitizer.bypassSecurityTrustResourceUrl(urlComputed);
  }

  convertToBoolean(value: any): boolean {
    switch (value) {
      case true:
      case "true":
      case 1:
      case "1":
      case "on":
      case "yes":
        return true;
      default:
        return false;
    }
  }

  ngAfterViewInit(): void {
    this.loadGraphEditor();
    this.clearGraph();
  }

  //this function is necessary, so older chatbots that may not have all the properties can have them added without breaking the software
  normalizeChatbotProperties(chatbot: Chatbot) {
    let initialSessionData: SessionRegisterModel = {
      initialIntent: '',
      label: '',
      chatbotDisplayAvatar: '',
      chatbotDisplayName: '',
      userDisplayAvatar: '',
      userDisplayName: '',
      callbackUrl: '',
    };

    if (!chatbot.properties) {
      let properties: Properties = {
        dataSlots: [],
        initialSession: initialSessionData,
        allowAnonymousSession: false,
        maxOpenAnonymousSessions: 0,
        maxHoursDurationAnonymousSession: 0,
        botTypingCharactersPerSecond: 0,
        readDelayCharactersPerSecond: 0,
        createSessionSecret: ''
      }
      chatbot.properties = properties;
    }

    if (!chatbot.properties.initialSession) {
      chatbot.properties.initialSession = initialSessionData;
    }

  }

  openCreateDataSlotDialog(slotIndex: number): void {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    if (!this.chatbot)
      return;
    let dataSlot: DataSlot;
    if (slotIndex === -1) {
      dataSlot = {
        name: "",
        dataType: 'TEXT',
        initialValue: '',
        description: '',
      };
    } else {
      dataSlot = this.chatbot.properties.dataSlots[slotIndex];
    }

    this.normalizeChatbotProperties(this.chatbot);

    const dialogRef = this.dialog.open(CreateDataSlot, {
      data: {
        dataSlot: dataSlot,
        slotIndex: slotIndex,
        existingSlots: this.chatbot.properties.dataSlots
      },
      width: '60%',
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (!this.chatbot)
        return;
      if (result) {
        if (slotIndex === -1)
          this.chatbot.properties.dataSlots.push(result.dataSlot);
        else
          this.chatbot.properties.dataSlots[slotIndex] = result.dataSlot;
      }

    });
  }


  openEditChatnodeDialog(selectedNode: any): void {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    let jsonChatNode: string = selectedNode.chatnode;
    let chatNode = this.authoringUtilsService.getChatNodeFromJson(jsonChatNode);

    const dialogRef = this.dialog.open(EditChatnode, {
      width: '80%',
      disableClose: true,
      data: {
        chatNode: chatNode,
        chatbotMediaList: this.chatbotMediaList,
        chatbotAiAssistantList: this.chatbotAiAssistantList,
        currentNode: selectedNode,
        dataSlots: this.chatbot ? this.chatbot.properties.dataSlots : []
      },
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (result) {
        if (selectedNode) {
          selectedNode.chatnode = this.authoringUtilsService.getJsonStringFromChatnode(result);
          selectedNode.value = result.label;
          selectedNode.id = result.id;

          if (result.startNode === false && result.finishNode === false) {
            this.setSelectedNodeBackgroundColor(null, selectedNode);
          } else {
            if (result.startNode == true) {
              this.setSelectedNodeBackgroundColor('lightgreen', selectedNode)
            }
            if (result.finishNode == true) {
              this.setSelectedNodeBackgroundColor('#ffcccb', selectedNode);
            }
          }
        }
        this.chatbotModified = true;
        this.updateGraph();
      }
    });
  }

  private updateGraph() {
    // this.graph.getDataModel().endUpdate();
    // if (this.selectedNode)
    //   this.graph.refresh();
    //
    // this.saveBot();
  }


  private setSelectedNodeBackgroundColor(color: string | null, selectedNode: any) {
    // Get the current style object from the cell
    const style = selectedNode.style || {};

    // Clone and update the fillColor
    const newStyle = { ...style, fillColor: color ?? undefined };

    // Apply the new style to the cell
    this.graph.setCellStyle(newStyle, [selectedNode]);
  }


  openEditNodeTransitionDialog(selectedNode: any): void {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    let jsonNodeTransition: string = selectedNode.nodeTransition;
    let nodeTransition = this.authoringUtilsService.getNodeTransitionFromJson(jsonNodeTransition);
    const dialogRef = this.dialog.open(EditNodeTransition, {
      width: '80%',
      data: {
        nodeTransition: nodeTransition,
        supportedModelsMap: this.supportedModelsMap,
        dataSlots: this.chatbot ? this.chatbot.properties.dataSlots : []
      },
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (result) {
        if (selectedNode) {
          selectedNode.nodeTransition = this.authoringUtilsService.getJsonStringFromNodeTransition(result);
          selectedNode.value = result.text;
        }
        this.chatbotModified = true;
        this.updateGraph();
      }
    });
  }

  loadGraphEditor() {
    // Disables the built-in context menu
    InternalEvent.disableContextMenu(this.container);
    // Creates the graph inside the given container
    const graph = new Graph(this.container);
    this.graph = graph;

    this.graph.keepEdgesInForeground = true;

    // Enhance connector usability
    graph.setDisconnectOnMove(false); // Keep connections attached when moving nodes

    // Ensure edges connect to the node perimeter (boundary) instead of the center
    const defaultStyle = this.graph.getStylesheet().getDefaultVertexStyle();
    defaultStyle.perimeter = Perimeter.RectanglePerimeter;


    this.graph.setConnectable(true);
    // Enables rubberband selection
    new RubberBandHandler(graph);

    const imageSource: string = `${environment.apiUrl}` + '/assets/images/connector.gif';


    const connectionHandler: ConnectionHandler|undefined = graph.getPlugin('ConnectionHandler');
    if (connectionHandler)
    connectionHandler.connectImage = new ImageBox(
      `${imageSource}`,
      16,
      16
    );

    const toolbar = new EditorToolbar(this.tbContainer);



    this.graph.addListener(InternalEvent.CLICK, (sender: any, evt: any) => {
      const vertexID = evt.getProperty('cell');
      if (vertexID) {
        this.selectedNode = vertexID;
        if (this.selectedNode.edge) {
          // console.log('Edge was clicked');
        }
        if (this.selectedNode.vertex) {
          // console.log('VERTEX was clicked');
        }


      } else {
        this.selectedNode = null;

      }
    });

    // Assuming `graph` is your instance of `mxGraph`
    this.graph.getDataModel().addListener(InternalEvent.CHANGE, (sender: any, evt: any) => {
      this.chatbotModified = true;
      this.resetEdgesIds();
      this.changeDetectorRef.detectChanges();
    });

    this.graph.addListener(InternalEvent.DOUBLE_CLICK, (sender: any, evt: any) => {
      const vertexID = evt.getProperty('cell');
      // console.log(' DBLclicked.', vertexID);
      if (vertexID) {
        this.selectedNode = vertexID;
        if (this.selectedNode.edge) {
          if (!(this.selectedNode.nodeTransition)) {
            let nodeTransition = new NodeTransition(this.selectedNode.value, "source", "target");
            this.selectedNode.nodeTransition = this.authoringUtilsService.getJsonStringFromNodeTransition(nodeTransition);
          }

          this.openEditNodeTransitionDialog(this.selectedNode);
        } else if (this.selectedNode.vertex) {

          //open dialog to edit the chatnode
          if (!(this.selectedNode.chatnode))
            return;
          this.openEditChatnodeDialog(this.selectedNode);
        }
      } else {
        this.selectedNode = null;
        // console.log('Graph was DBLclicked.');
      }
      // this.selectedNode = null;
    });


    new KeyHandler(graph);


    // Gets the default parent for inserting new cells. This
    // is normally the first child of the root (ie. layer 0).
    const parent = graph.getDefaultParent();
    // Adds cells to the model in a single step
    graph.getDataModel().beginUpdate();
    try {
      const helloBlock = graph.insertVertex(parent, '', "Hello,", 20, 150, 80, 30);
      const worldBlock = graph.insertVertex(parent, '', "World!", 200, 150, 80, 30);
      graph.insertEdge(parent, '', "", helloBlock, worldBlock);
    } finally {
      // Updates the display
      graph.getDataModel().endUpdate();
    }
  }


  addNode() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    if (!this.graph)
      return;
    const parent = this.graph.getDefaultParent();

    this.graph.getDataModel().beginUpdate();
    try {
      let cn: ChatNode = new ChatNode();
      cn.label = "New chatnode";
      cn.id = uuidv4();

      const newNode: any = this.graph.insertVertex(parent, cn.id, cn.label, 20, 10, 80, 30);
      newNode.chatnode = this.authoringUtilsService.getJsonStringFromChatnode(cn);

    } finally {
      // Updates the display
      this.graph.getDataModel().endUpdate();
    }
  }

  addDecisionNode() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    if (!this.graph)
      return;
    const parent = this.graph.getDefaultParent();

    this.graph.getDataModel().beginUpdate();
    try {
      let dn: ChatNode = new ChatNode();
      dn.label = "DECISION NODE";
      dn.decisionNode = true;
      dn.id = uuidv4();

      const newNode: any = this.graph.insertVertex(parent, dn.id, dn.label, 20, 10, 80, 30, { shape: 'rhombus' });
      newNode.chatnode = this.authoringUtilsService.getJsonStringFromChatnode(dn);

    } finally {
      // Updates the display
      this.graph.getDataModel().endUpdate();
    }
  }



  removeStrayTransitions() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    if (!this.graph)
      return;


    let edges: any[] = this.graph.getChildEdges(this.graph.getDefaultParent());
    let cellsToRemove: any[] = [];

    edges.forEach(e => {
      if (!e.target && !e.source)
        cellsToRemove.push(e);
    });
    // console.log('Edges to be removed:', cellsToRemove)

    this.graph.getDataModel().beginUpdate();
    try {
      this.graph.removeCells(cellsToRemove, true);
      this.selectedNode = null;
    } finally {
      // Updates the display
      this.graph.getDataModel().endUpdate();
    }
  }

  removeSelected() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    if (!this.graph)
      return;

    if (!this.selectedNode)
      return;

    this.graph.getDataModel().beginUpdate();
    try {
      let cellsToRemove: any[] = [];
      cellsToRemove.push(this.selectedNode);
      this.graph.removeCells(cellsToRemove, true);
      this.selectedNode = null;
    } finally {
      // Updates the display
      this.graph.getDataModel().endUpdate();
    }
  }

  clearGraph() {
    if (!this.graph) return;

    const parent = this.graph.getDefaultParent();

    this.graph.getDataModel().beginUpdate();
    try {
      // Get all vertices + edges under the default layer (not the root)
      const cellsToRemove: Cell[] = this.graph.getChildCells(parent, true, true);

      if (cellsToRemove.length > 0) {
        this.graph.removeCells(cellsToRemove, true);
      }

      this.selectedNode = null;
      this.graph.clearSelection();
    } finally {
      this.graph.getDataModel().endUpdate();
    }
  }

  buildChatNodeFromVertice(vertice: any): ChatNode {
    if (vertice.chatnode) {

      return vertice.value;
    }

    let chatNode: ChatNode = new ChatNode();
    chatNode.id = vertice.id;
    chatNode.addMatchingExample(vertice.value);
    chatNode.addText(vertice.value)
    return chatNode;
  }

  buildNodeTransitionFromEdge(edge: any): NodeTransition {
    // // if (!edge.value || !edge.source || !edge.target) return null;
    let nodeTransition: NodeTransition = new NodeTransition(
      edge.value ? edge.value : "",
      edge.source ? edge.source.id : "",
      edge.target ? edge.target.id : "",
      edge.id ? edge.id : null);
    if (!edge.value || !edge.source || !edge.target)
      //console.log(edge);

    //try to extract the ID from the transition if present
    if (edge.nodeTransition) {
      let obj = JSON.parse(edge.nodeTransition);
      if (obj.id) {
        edge.id = obj.id;
      }
    }

    return nodeTransition;
  }

  decorateButtonsAndGraphBasedOnChatbotEditability() {

    this.chatbotEditable = !!this.chatbot?.editable;
    if (!this.chatbotEditable) {
      this.container.style.backgroundColor = "rgba(128,128,128,0.33)";
    } else {
      this.container.style.backgroundColor = "rgba(255,255,255,0.33)";
    }
    this.graph.setEnabled(this.chatbotEditable);
  }


  loadGraphXml(chatbotContent: string) {
    this.decorateButtonsAndGraphBasedOnChatbotEditability();
    let xml: string = '';

    /*This try catch is temporary so we can migrate the content from retrieveing encoded to plain xml*/
    try {
      xml = atob(chatbotContent);
    } catch (e) {
      xml = chatbotContent;
    }

    // let model = new GraphDataModel();
    const serializer = new ModelXmlSerializer(this.graph.getDataModel());
    serializer.import(xml);
  }

  navigateToMediaLibraryComponent() {
    // console.log('navigate to media library. bot id: ', this.chatbotId);
    this.router.navigateByUrl('/authorcanvas/'+ this.chatbotId +'/media-library');
  }

  openDialogChatbotTranslation() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    this.populateChatbotNodesAndTransitionsFromGraph();

    //open dialog here to populate session register dada
    const dialogRef = this.dialog.open(ChatbotTranslation, {
      width: '80%',
      height: '95%',
      disableClose: true,
      data: {
        chatbot: this.chatbot
      },
    });

    dialogRef.afterClosed().subscribe((result: any) => {
      if (result) {
        this.chatbotModified = true;

        //apply nodes and transtions to graph
        this.applyNodesAndTransitionsFromChatbotToGraph(this.chatbot);

        console.log('user clicked OK', result);
        console.log('user clicked OK', this.chatbot);

      } else {
        console.log('user clicked cancel');
      }
    });
  }


  findChatNodeById(chatNodeId: string): ChatNode | undefined {
    return this.chatbot?.chatNodes.find((node) => node.id === chatNodeId);
  }

  findNodeTransitionById(nodeTransitionId: string): NodeTransition | undefined {
    return this.chatbot?.nodeTransitions.find((transition) => transition.id === nodeTransitionId);
  }

  applyNodesAndTransitionsFromChatbotToGraph(chatbot: Chatbot | undefined) {
    if (!chatbot) return;
    let vertices: any[] = this.graph.getChildVertices()
    let edges: any[] = this.graph.getChildEdges(this.graph.getDefaultParent());
    edges.forEach((edge: any) => {
      if (edge.nodeTransition) {
        let nodeTransition = this.findNodeTransitionById(edge.id);
        if (nodeTransition) {
          edge.nodeTransition = JSON.stringify(nodeTransition);
        }
      }
    });

    vertices.forEach((vertice: any) => {
      if (vertice.chatnode) {
        let chatNode = this.findChatNodeById(vertice.id);
        if (chatNode) {
          vertice.chatnode = this.authoringUtilsService.getJsonStringFromChatnode(chatNode);
        }
      }
    });


  }





  navigateToAiAssistantsComponent() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    this.router.navigateByUrl('/authorcanvas/' + this.chatbotId + '/ai-assistant');
  }

  navigateToKnowledgeComponent() {
    if (!this.chatbotEditable) {
      this.showErrorMessage("Chatbot not editable.");
      return;
    }

    this.router.navigateByUrl('/authorcanvas/' + this.chatbotId + '/knowledge-library');
  }

  endChatWithBotClick() {
    this.demoSessionId = undefined;
    this.demoChatbotUrl = undefined;
    this.displayChatbotWidget = false;
  }

}
