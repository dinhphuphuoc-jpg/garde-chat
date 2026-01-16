import {Component, OnInit} from '@angular/core';
import {SharedMaterialModule} from '../shared-material.module';
import {FormsModule} from '@angular/forms';
import {ChatbotService} from '../service/chatbot-service';
import {DomSanitizer} from '@angular/platform-browser';
import {environment} from "../../environments/environment";
import {AuthService} from '../service/auth-service';
import {AuthoringUtilsService} from '../service/authoring-utils-service';
import {SnackbarService} from '../service/snackbar-service';
import {ActivatedRoute, Router} from '@angular/router';
import {Chatbot} from '../models/chatbot.model';
import {provideNativeDateAdapter} from '@angular/material/core';
import {ChatNode} from '../models/chat-node.model';
import {Language} from '../models/language.model';
import {Utterance} from '../models/utterance.model';
import {AlternateLanguageEntry} from '../models/alternate-language-entry.model';
import {NodeTransition} from '../models/node-transition.model';
import * as XLSX from 'xlsx';

// Add TextFieldModule to your @Component imports

@Component({
  selector: 'app-chatbot-translation',
  imports: [SharedMaterialModule, FormsModule],
  providers: [provideNativeDateAdapter()],
  templateUrl: './chatbot-translation.html',
  styleUrl: './chatbot-translation.scss',
  // changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ChatbotTranslation implements OnInit {
  environmentApiUrl: string = '';
  chatbotId: string = '';
  chatbot: any|Chatbot = null;
  chatbotModified: boolean = false;
  loading: boolean = false;
  dataSourceUtterances: FlatUtterance[] = [];
  dataSourceNodeTransitions: FlatNodeTransition[] = [];
  tableUtterancesDisplayColumns: string[] = [];
  tableNodeTransitionsDisplayColumns: string[] = [];
  supportedLanguages: Language[] = [];
  selectedLanguages: Language[] = [];

  constructor(
    private chatbotService: ChatbotService,
    private domSanitizer: DomSanitizer,
    private authService: AuthService,
    private snackbarService: SnackbarService,
    private authoringUtilsService: AuthoringUtilsService,
    private route: ActivatedRoute, private router: Router
  ) {


  }

  ngOnInit(): void {
    this.signInCheck();
    this.environmentApiUrl = environment.apiUrl;
    this.route.paramMap.subscribe((params: any) => {
      let id = params.get('chatbotId');
      this.chatbotId = id;
      this.loading = true;

      this.chatbotService.getSupportedLanguages().subscribe({
        next: (value: any) => {
          this.supportedLanguages = value;
          // this.supportedLanguages.forEach((sl: Language) => this.columnsToDisplayUtterances.push(sl.code + '_utteranceText'));
          // this.columnsToDisplayUtterances.push(...this.supportedLanguages.map(sl => `${sl.code}_utteranceText`));
          this.loadChatbot();
        },
        error: (err: any) => {
          let errorMessage: string = 'Error loading the chatbot';
          if (err.headers.get('chatbot-error-message')) {
            errorMessage = err.headers.get('chatbot-error-message');
          }
          this.snackbarService.openSnackBar(errorMessage, "error");
        },
      });
    });
  }

  exportToExcel(filename: string = 'TableData.xlsx') {
    // 1. Create a new empty workbook
    let workbook: XLSX.WorkBook = XLSX.utils.book_new();

    // 2. Convert the first table to a worksheet
    let worksheetUtterances: XLSX.WorkSheet = XLSX.utils.json_to_sheet(this.dataSourceUtterances);
    // Add it to the workbook with a specific tab name
    XLSX.utils.book_append_sheet(workbook, worksheetUtterances, 'Utterances');

    // 3. Convert the second table to a worksheet
    const worksheetTransitions: XLSX.WorkSheet = XLSX.utils.json_to_sheet(this.dataSourceNodeTransitions);
    // Add it to the workbook with a different tab name
    XLSX.utils.book_append_sheet(workbook, worksheetTransitions, 'Transitions');

    // 4. Generate the file and trigger download
    XLSX.writeFile(workbook, filename);
  }

  onFileUpload(event: any) {
    const file = event.target.files[0];
    const reader = new FileReader();

    reader.onload = (e: any) => {
      const binaryStr = e.target.result;
      const workbook = XLSX.read(binaryStr, { type: 'binary' });

      // Access specific sheets by the names we gave them
      const utterancesSheet = workbook.Sheets['Utterances'];
      const transitionsSheet = workbook.Sheets['Transitions'];

      if (utterancesSheet) {
        const utterancesData = XLSX.utils.sheet_to_json(utterancesSheet);
        this.updateUtterancesDataFromExcel(utterancesData);

      }

      if (transitionsSheet) {
        const transitionsData = XLSX.utils.sheet_to_json(transitionsSheet);
        this.updateNodeTransitionsDataFromExcel(transitionsData);
      }
    };
    reader.readAsArrayBuffer(file);
  }

  /**
   * Updates the utterances data in `dataSourceUtterances` using the provided Excel data.
   * Matches rows based on `chatNodeUuid` and `utteranceId` and updates their values for supported languages.
   *
   * @param {any} data - An array of objects containing the updated utterance data from the Excel sheet.
   * Each object should include `chatNodeUuid`, `utteranceId`, and language-specific utterance text fields.
   * @return {void} No value is returned by this method.
   */
  updateUtterancesDataFromExcel(data: any) {
    if (!data || data.length === 0) return;
    this.dataSourceUtterances.forEach(row => {
      const updatedRow = data.find((d: { chatNodeUuid: string; utteranceId: string; }) => d.chatNodeUuid === row.chatNodeUuid && d.utteranceId === row.utteranceId);
      if (updatedRow) {
        for (let supportedLanguage of this.supportedLanguages) {
          row[`${supportedLanguage.code}_utteranceText`] = updatedRow[`${supportedLanguage.code}_utteranceText`];
        }
      }
    });
  }

  /**
   * Updates the node transitions data from the provided Excel data.
   *
   * @param {any} data - The data object containing node transition information, typically parsed from an Excel file.
   *                      Each entry in the data should include a `nodeTransitionId` and language-specific transition text fields.
   * @return {void} Does not return a value.
   */
  updateNodeTransitionsDataFromExcel(data: any) {
    if (!data || data.length === 0) return;
    this.dataSourceNodeTransitions.forEach(row => {
      const updatedRow = data.find((d: { nodeTransitionId: string; }) => d.nodeTransitionId === row.nodeTransitionId);
      if (updatedRow) {
        for (let supportedLanguage of this.supportedLanguages) {
          row[`${supportedLanguage.code}_transitionText`] = updatedRow[`${supportedLanguage.code}_transitionText`];
        }
      }
    }
    )

  }

  // updateTableData(newRows: any[]) {
  //   const currentData = [...this.dataSource.data];
  //
  //   newRows.forEach(newRow => {
  //     const index = currentData.findIndex(item => item.id === newRow.id);
  //     if (index > -1) {
  //       // If ID exists, update the row
  //       currentData[index] = { ...currentData[index], ...newRow };
  //     } else {
  //       // Optional: If ID doesn't exist, you could push it as a new record
  //       currentData.push(newRow);
  //     }
  //   });
  //
  //   this.dataSource.data = currentData;
  // }

  getLanguageName(languageCode: string): string {
    const language = this.supportedLanguages.find(lang => lang.code === languageCode);
    return language ? language.name : 'Unknown';
  }

  toggleSelectedLanguage(languageObject: Language) {
    let index = this.selectedLanguages.indexOf(languageObject);
    index >= 0 ? this.selectedLanguages.splice(index, 1) : this.selectedLanguages.push(languageObject);
    this.resetTablesDisplayColumns();
  }

  isLanguageSelected(languageCode: string) {
    return this.selectedLanguages.find(language => language.code === languageCode);
  }

  getFlagIconBasedOnLanguage(languageCode: string): string {
    return this.authoringUtilsService.getFlagIconBasedOnLanguage(languageCode);
  }

  signInCheck() {
    if (!this.authService.isUserSignedin()) {
      this.router.navigateByUrl('clientsignin');
      return;
    }
  }

  findUtteranceByChatNodeAndUtteranceId(chatNodeUuid: string, utteranceId: string): Utterance|undefined {
    return this.chatbot.chatNodes.find((cn: { uuid: string; }) => cn.uuid === chatNodeUuid)?.utterances.find((u: { id: string; }) => u.id === utteranceId);
  }

  saveChatbot() {
    this.applyTranslationsToChatbotDescriptor();
    this.chatbotService.saveBot(this.chatbot).subscribe({
      next: (value: any) => {
        this.snackbarService.openSnackBar('Chatbot saved successfully', "success");
      },
      error: (err: any) => {
        let errorMessage: string = 'Error saving the chatbot';
        if (err.headers.get('chatbot-error-message')) {
          errorMessage = err.headers.get('chatbot-error-message');
        }
        this.snackbarService.openSnackBar(errorMessage, "error");
      },
      complete: () => {
        this.chatbotModified = false;
        this.snackbarService.openSnackBar('Chatbot saved successfully', "success");
      }
    }

    );
  }

  /**
   * Applies translations from a flattened data structure to the chatbot descriptor.
   *
   * This method performs two main operations:
   * 1. Iterates through the `dataSourceUtterances` and updates the corresponding utterances in the chatbot descriptor
   *    by populating their `alternateLanguageArray` property with translations in all supported languages.
   * 2. Iterates through the chatbot descriptor's chat nodes and their respective utterances, updating their
   *    `alternateLanguageArray` property with translations based on the selected languages.
   *
   * The translations for each language are fetched based on the language code and the flattened utterance text.
   *
   * @return {void} The method does not return a value. It updates the chatbot descriptor and utterances in place.
   */
  applyTranslationsToChatbotDescriptor() {
    //applying the translations to the chat nodes utterances
    this.chatbot.chatNodes.forEach((cn: ChatNode) => {
      cn.utterances.forEach((u: Utterance) => {
        let flatChatNode: FlatUtterance = this.dataSourceUtterances.find(fu => fu.chatNodeUuid === cn.uuid && fu.utteranceId === u.id)!;
        u.alternateLanguageArray = [];
        for (let supportedLanguage of this.supportedLanguages) {
          let alternateLanguageValue: string|undefined = flatChatNode[`${supportedLanguage.code}_utteranceText`];
          if (alternateLanguageValue && alternateLanguageValue.trim().length > 0) {
            u.alternateLanguageArray.push({code: supportedLanguage.code, value: alternateLanguageValue});
          }
        }
      });
    });

    //applying the translations to the node transitions
    this.chatbot.nodeTransitions.forEach((nt: NodeTransition) => {
      if (nt.passThroughTransition) return;
      let flatNodeTransition: FlatNodeTransition = this.dataSourceNodeTransitions.find(fn => fn.nodeTransitionId === nt.id)!;
      nt.alternateLanguageLabelArray = [];
      for (let supportedLanguage of this.supportedLanguages) {
        let alternateLanguageValue: string|undefined = flatNodeTransition[`${supportedLanguage.code}_transitionText`];
        if (alternateLanguageValue && alternateLanguageValue.trim().length > 0) {
          nt.alternateLanguageLabelArray.push({code: supportedLanguage.code, value: alternateLanguageValue});
        }
      }
    });

  }

  loadChatbot() {
    this.chatbotService.getBotById(this.chatbotId).subscribe({
      next: (value: any) => {
        this.chatbot = value;
        this.flattenUtterances();
        this.flattenNodeTransitions();
        this.resetTablesDisplayColumns();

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
        this.loading = false;
      },
    });
  }

  /**
   * Flattens the node transition data by iterating through the list of node transitions,
   * constructing a simplified representation of each valid transition, and appending
   * it to the data source array. Each flattened transition includes localized text
   * for supported languages.
   *
   * @return {void} This method does not return a value.
   */
  flattenNodeTransitions() {
    this.chatbot.nodeTransitions.forEach((nt: NodeTransition) => {
      if (nt.passThroughTransition) return;
      let flatNodeTransition: FlatNodeTransition = {
        nodeTransitionId: nt.id,
        nodeTransitionText: nt.text ? nt.text : '',
      }

      this.supportedLanguages.forEach(sl => {
        flatNodeTransition[`${sl.code}_transitionText`] = this.findNodeTransitionTextBasedOnLanguage(nt, sl.code);
      });

       this.dataSourceNodeTransitions.push(flatNodeTransition);
      });
  }

  /**
   * Flattens the utterances of chat nodes into a format suitable for processing or storage.
   * Iterates through all chat nodes in the chatbot, extracts their utterances,
   * and creates a consolidated structure by associating each utterance with its
   * respective chat node information and language-specific utterance texts.
   *
   * @return {void} Does not return a value. The method populates the `dataSourceUtterances`
   * array with flat representations of chat node utterances.
   */
  flattenUtterances() {
    this.chatbot.chatNodes.forEach((cn: ChatNode) => {
      if (cn.decisionNode) return;
      cn.utterances.forEach((u: Utterance) => {
        let flatChatNode: FlatUtterance = {
          chatNodeUuid: cn.uuid,
          chatNodeLabel: cn.label,
          utteranceId: u.id ? u.id : '',
          utteranceText: u.utteranceText ? u.utteranceText : '',
        }

        this.supportedLanguages.forEach(sl => {
          flatChatNode[`${sl.code}_utteranceText`] = this.findUtteranceTextBasedOnLanguage(u, sl.code);
        });
        this.dataSourceUtterances.push(flatChatNode);
      });
    });
  }

  resetTablesDisplayColumns() {
    this.tableUtterancesDisplayColumns = ['chatNodeUuid', 'chatNodeLabel', 'utteranceId', 'utteranceText'];
    this.tableNodeTransitionsDisplayColumns = ['nodeTransitionId', 'nodeTransitionText'];

    for (let selectedLanguage of this.selectedLanguages) {
        this.tableUtterancesDisplayColumns.push(selectedLanguage.code + '_utteranceText');
        this.tableNodeTransitionsDisplayColumns.push(selectedLanguage.code + '_transitionText');
    }


  }

  /**
   * Retrieves the text of an utterance based on the specified language code.
   *
   * @param {Utterance} utterance - The utterance object containing language-specific text entries.
   * @param {string} languageCode - The language code to find the corresponding text for.
   * @return {string} The text corresponding to the specified language code, or an empty string if not found.
   */
  findUtteranceTextBasedOnLanguage(utterance: Utterance, languageCode: string): string {
    if (!utterance.alternateLanguageArray || utterance.alternateLanguageArray.length === 0)
      return '';

    let altLanguageEntry: AlternateLanguageEntry|undefined = utterance.alternateLanguageArray.find((ale: AlternateLanguageEntry) => {
      return ale.code === languageCode;
    });

    if (!altLanguageEntry)
      return '';
    return altLanguageEntry.value;
  }

  /**
   * Finds the node transition text based on the provided language code.
   *
   * @param {NodeTransition} nodeTransition - The node transition object containing alternate language label entries.
   * @param {string} languageCode - The language code used to find the corresponding text.
   * @return {string} The text associated with the given language code, or an empty string if not found.
   */
  findNodeTransitionTextBasedOnLanguage(nodeTransition: NodeTransition, languageCode: string): string {
    if (!nodeTransition.alternateLanguageLabelArray || nodeTransition.alternateLanguageLabelArray.length === 0)
      return '';

    let altLanguageEntry: AlternateLanguageEntry|undefined = nodeTransition.alternateLanguageLabelArray.find((ale: AlternateLanguageEntry) => {
      return ale.code === languageCode;
    });

    if (!altLanguageEntry)
      return '';
    return altLanguageEntry.value;
  }

}

export interface FlatUtterance {
  chatNodeUuid: string;
  chatNodeLabel: string;
  utteranceId: string;
  utteranceText: string;
  [key: string]: string;

}

export interface FlatNodeTransition {
  nodeTransitionId: string;
  nodeTransitionText: string;
  [key: string]: string;
}


