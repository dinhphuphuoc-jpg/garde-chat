import {AfterViewInit, ChangeDetectorRef, Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {ChatbotService} from "../service/chatbot.service";
import {Chatbot} from "../models/chatbot.model";
import {ChatNode} from "../models/chat-node.model";
import {NodeTransition} from "../models/node-transition.model";
import {MatDialog} from "@angular/material/dialog";
import {DialogEditChatnodeComponent} from "../dialog-edit-chatnode/dialog-edit-chatnode.component";
import {DataSlot, DataType} from "../models/data-slot.model";
import {DialogCreateDataSlotComponent} from "../dialog-create-data-slot/dialog-create-data-slot.component";
import {DialogEditNodeTransitionComponent} from "../dialog-edit-node-transition/dialog-edit-node-transition.component";
import {AuthService} from "../service/auth.service";
import {ActivatedRoute, Router} from '@angular/router';
import {SessionRegisterModel} from "../models/session-register.model";
import {DialogChatbotPropertiesComponent} from "../dialog-chatbot-properties/dialog-chatbot-properties.component";
import {Properties} from "../models/properties.model";
import {environment} from "../../environments/environment";
import {AuthoringUtilsService} from "../service/authoring-utils.service";
import {ChatbotMediaLibraryService} from "../service/chatbot-media-library.service";
import {ChatbotMedia} from "../models/chatbot-media.model";
import {ChatbotAiAssistant} from "../models/chatbot-ai-assistant.model";
import {ChatbotAiAssistantService} from "../service/chatbot-ai-assistant.service";
import {DialogErrorMessageComponent} from "../dialog-error-message/dialog-error-message.component";
import {CanLeaveCanvas} from "./can-leave-canvas";
import {LlmModelDescriptor} from "../models/llm-model-descriptor.model";
import {LlmModelsService} from "../service/llm-models.service";
import {UUID} from "angular2-uuid";
import {
    DialogChatbotValidationErrorsComponent
} from "../dialog-chabot-validation-errors/dialog-chatbot-validation-errors.component";


declare var initChatBotWidget: Function;
declare var stopChatBotWidget: Function;

declare var mxEvent: any;
declare var mxGraph: any;
declare var mxRubberband: any;
declare var mxKeyHandler: any;
declare var mxUtils: any;
declare var mxCodec: any;
declare var mxGeometry: any;
declare var mxCell: any;
declare var mxCellOverlay: any;
declare var mxToolbar: any;
declare var mxConnectionHandler: any;
declare var mxConstants: any;
declare var mxObjectCodec: any
declare var mxCodecRegistry: any
declare var mxImage: any;


@Component({
    selector: 'app-author-canvas',
    templateUrl: './author-canvas.component.html',
    styleUrls: ['./author-canvas.component.scss']
})
export class AuthorCanvasComponent implements OnInit, AfterViewInit, CanLeaveCanvas {
    @ViewChild("graphContainer") containerElementRef: ElementRef | any;
    @ViewChild("toolbarContainer") toolbarElementRef: ElementRef | any;
    graph: any;
    selectedNode: any;
    chatbot?: Chatbot;
    chatbotModified: boolean = false;
    showFiller: boolean = false;
    drawerOpened: boolean = true;
    demoSessionId?: string;
    environmentApiUrl: string = '';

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
        private llmModelsService: LlmModelsService,
        private mediaService: ChatbotMediaLibraryService,
        private dialog: MatDialog,
        private authService: AuthService,
        private aiAssistantService: ChatbotAiAssistantService,
        private authoringUtilsService: AuthoringUtilsService,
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
        let edges: any[] = this.graph.getChildEdges();
        edges.forEach((edge: any) => {
            if (edge.nodeTransition) {
                let nodeTransitionObj: NodeTransition = JSON.parse(edge.nodeTransition);
                if (nodeTransitionObj.id) {
                    edge.id = nodeTransitionObj.id;
                }
            } else {
                edge.id = UUID.UUID();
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
                alert(errorMessage);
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

        let encoder = new mxCodec();
        let node = encoder.encode(this.graph.getModel());

        let xmlContent = mxUtils.getPrettyXml(node);
        let listOfChatNodes: ChatNode[] = [];
        let listOfNodeTransitions: NodeTransition[] = [];

        let vertices: any[] = this.graph.getChildVertices()
        let edges: any[] = this.graph.getChildEdges();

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
        const dialogRef = this.dialog.open(DialogErrorMessageComponent, {
            data: err,
            disableClose: true,
        });
    }

    hideValidationErrorsOverlay() {
        let vertices: any[] = this.graph.getChildVertices()
        let edges: any[] = this.graph.getChildEdges();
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
        let edges: any[] = this.graph.getChildEdges();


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
        let overlay = new mxCellOverlay(
            new mxImage(`${environment.apiUrl}` + '/assets/images/overlays/error.png', 16, 16),
            errors);
        overlay.addListener(mxEvent.CLICK, (sender: any, evt2: any) => {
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
                    const dialogRef = this.dialog.open(DialogChatbotValidationErrorsComponent, {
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
        const dialogRef = this.dialog.open(DialogChatbotPropertiesComponent, {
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
                    let sessionId: string = result.sessionId;
                    initChatBotWidget({
                        sessionId: sessionId
                    });
                    this.demoSessionId = result.sessionId;
                }
            );
        } catch (err) {
            this.endChatWithBotClick();
            alert(err);
        }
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

    //this function is necessary so older chatbots that may not have all the properties can have them added without breaking the software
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

        const dialogRef = this.dialog.open(DialogCreateDataSlotComponent, {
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

        const dialogRef = this.dialog.open(DialogEditChatnodeComponent, {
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
        // this.graph.getModel().endUpdate();
        // if (this.selectedNode)
        //   this.graph.refresh();

        // this.saveBot(false);
    }

    private setSelectedNodeBackgroundColor(color: string | null, selectedNode: any) {
        let style = this.graph.getModel().getStyle(selectedNode);
        let newStyle = mxUtils.setStyle(style, mxConstants.STYLE_FILLCOLOR, color);
        let cs = new Array();
        cs[0] = selectedNode;
        this.graph.setCellStyle(newStyle, cs);
    }

    openEditNodeTransitionDialog(selectedNode: any): void {
        if (!this.chatbotEditable) {
            this.showErrorMessage("Chatbot not editable.");
            return;
        }

        let jsonNodeTransition: string = selectedNode.nodeTransition;
        let nodeTransition = this.authoringUtilsService.getNodeTransitionFromJson(jsonNodeTransition);
        const dialogRef = this.dialog.open(DialogEditNodeTransitionComponent, {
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
        mxEvent.disableContextMenu(this.container);
        // Creates the graph inside the given container
        const graph = new mxGraph(this.container);
        this.graph = graph;
        this.graph.setConnectable(true);
        // Enables rubberband selection
        new mxRubberband(graph);

        mxConnectionHandler.prototype.connectImage = new mxImage(`${environment.apiUrl}` + '/assets/images/connector.gif', 16, 16);

        const toolbar = new mxToolbar(this.tbContainer);

        this.graph.addListener(mxEvent.CLICK, (sender: any, evt: any) => {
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
        this.graph.getModel().addListener(mxEvent.CHANGE, (sender: any, evt: any) => {
            this.chatbotModified = true;
            this.resetEdgesIds();
            this.changeDetectorRef.detectChanges();
        });

        this.graph.addListener(mxEvent.DOUBLE_CLICK, (sender: any, evt: any) => {
            const vertexID = evt.getProperty('cell');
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


        new mxKeyHandler(graph);
        // this.addVertex(graph, toolbar, `${environment.apiUrl}` +'/assets/images/rectangle.gif', 100, 40, '');
        // this.addVertex(graph, toolbar, `${environment.apiUrl}` +'/assets/images/rounded.gif', 100, 40, 'shape=rounded');
        // this.addVertex(graph, toolbar, `${environment.apiUrl}` +'/assets/images/ellipse.gif', 40, 40, 'shape=ellipse');
        // this.addVertex(graph, toolbar, `${environment.apiUrl}` +'/assets/images/rhombus.gif', 40, 40, 'shape=rhombus');
        // this.addVertex(graph, toolbar, `${environment.apiUrl}` +'/assets/images/triangle.gif', 40, 40, 'shape=triangle');
        // this.addVertex(graph, toolbar, `${environment.apiUrl}` +'/assets/images/cylinder.gif', 40, 40, 'shape=cylinder');
//    this.addVertex(graph, toolbar, `${environment.apiUrl}` +'/assets/images/actor.gif', 30, 40, 'shape=actor');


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

    // addVertex(graph: any, toolbar: any, icon: any, w: any, h: any, style: any) {
    //   const vertex = new mxCell(null, new mxGeometry(0, 0, w, h), style);
    //   vertex.setVertex(true);
    //   const img = this.addToolbarItem(graph, toolbar, vertex, icon);
    //   img.enabled = true;
    //   graph.getSelectionModel().addListener(mxEvent.CHANGE, function () {
    //     const tmp = graph.isSelectionEmpty();
    //     mxUtils.setOpacity(img, (tmp) ? 100 : 20);
    //     img.enabled = tmp;
    //   });
    // }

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
        if (!this.chatbotEditable) {
            this.showErrorMessage("Chatbot not editable.");
            return;
        }

        if (!this.graph)
            return;
        const parent = this.graph.getDefaultParent();

        this.graph.getModel().beginUpdate();
        try {
            let cn: ChatNode = new ChatNode();
            cn.label = "New chatnode";
            cn.id = UUID.UUID();

            const newNode = this.graph.insertVertex(parent, cn.id, cn.label, 20, 10, 80, 30);
            newNode.chatnode = this.authoringUtilsService.getJsonStringFromChatnode(cn);

        } finally {
            // Updates the display
            this.graph.getModel().endUpdate();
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

        this.graph.getModel().beginUpdate();
        try {
            let dn: ChatNode = new ChatNode();
            dn.label = "DECISION NODE";
            dn.decisionNode = true;
            dn.id = UUID.UUID();

            const newNode = this.graph.insertVertex(parent, dn.id, dn.label, 20, 10, 80, 30, 'shape=rhombus');
            newNode.chatnode = this.authoringUtilsService.getJsonStringFromChatnode(dn);

        } finally {
            // Updates the display
            this.graph.getModel().endUpdate();
        }
    }

    // addTransition() {
    //   if (!this.graph)
    //     return;
    //   const parent = this.graph.getDefaultParent();
    //
    //   this.graph.getModel().beginUpdate();
    //   try {
    //     const edgeId = UUID.UUID();
    //     const cells = this.graph.getChildVertices();
    //
    //     this.graph.insertEdge(parent, edgeId, "FROIDS", cells[0], cells[1]);
    //
    //
    //   } finally {
    //     // Updates the display
    //     this.graph.getModel().endUpdate();
    //   }
    //
    // }


    removeStrayTransitions() {
        if (!this.chatbotEditable) {
            this.showErrorMessage("Chatbot not editable.");
            return;
        }

        if (!this.graph)
            return;


        let edges: any[] = this.graph.getChildEdges();
        let cellsToRemove: any[] = [];

        edges.forEach(e => {
            if (!e.target && !e.source)
                cellsToRemove.push(e);
        });
        // console.log('Edges to be removed:', cellsToRemove)

        this.graph.getModel().beginUpdate();
        try {
            this.graph.removeCells(cellsToRemove, true);
            this.selectedNode = null;
        } finally {
            // Updates the display
            this.graph.getModel().endUpdate();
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

        this.graph.getModel().beginUpdate();
        try {
            let cellsToRemove: any[] = [];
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
            let cellsToRemove: any[] = this.graph.getChildCells();
            cellsToRemove.push(this.selectedNode);
            this.graph.removeCells(cellsToRemove, true);
            this.selectedNode = null;
        } finally {
            // Updates the display
            this.graph.getModel().endUpdate();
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
        // if (!edge.value || !edge.source || !edge.target) return null;
        let nodeTransition: NodeTransition = new NodeTransition(
            edge.value ? edge.value : "",
            edge.source ? edge.source.id : "",
            edge.target ? edge.target.id : "",
            edge.id ? edge.id : null);
        if (!edge.value || !edge.source || !edge.target)
            console.log(edge);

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
        // const graph = new mxGraph(this.container);
        //
        // this.graph = graph;
        // this.graph.setConnectable(true);
        //
        // if (!!!this.chatbot)
        //   return;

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
        // let xml =  chatbotContent;  //this.localStorageService.getItem("graphbot");//mxUtils.getTextContent(container);

        let xmlDocument = mxUtils.parseXml(xml);

        let decoder = new mxCodec(xmlDocument);
        let node = xmlDocument.documentElement;

        decoder.decode(node, this.graph.getModel());
    }

    navigateToMediaLibraryComponent() {
        this.router.navigateByUrl('/authorcanvas/' + this.chatbotId + '/media-library');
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
        stopChatBotWidget();
    }

}
