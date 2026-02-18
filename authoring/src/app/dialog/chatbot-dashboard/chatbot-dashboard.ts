import {AfterViewInit, Component, Inject, NgZone, OnDestroy, OnInit} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogRef} from '@angular/material/dialog';
import {Subscription} from 'rxjs';
import {ChatbotSessionDataService} from '../../service/chatbot-session-data-service';
import {ChatbotService} from '../../service/chatbot-service';
import {SnackbarService} from '../../service/snackbar-service';
import {Chatbot} from '../../models/chatbot.model';
import {Language} from '../../models/language.model';
import {DashboardSessionData} from '../../models/dashboard-session-data.model';
import {DashboardSessionMetrics, TimeInterval} from '../../models/dashboard-session-metrics.model';
import {SharedMaterialModule} from '../../shared-material.module';
import {FormsModule} from '@angular/forms';

// Google Charts library
declare var google: any;

@Component({
  selector: 'app-dialog-chatbot-dashboard',
  imports: [
    SharedMaterialModule,
    FormsModule,
  ],
  templateUrl: './chatbot-dashboard.html',
  styleUrls: ['./chatbot-dashboard.scss']
})
export class ChatbotDashboard implements OnInit, AfterViewInit, OnDestroy {
  chatbot: Chatbot;
  isLoading = true;

  // Subscription management for memory leak prevention
  private sessionDataSubscription?: Subscription;

  // Original session data from backend
  private sessionData: DashboardSessionData[] = [];

  // Categorical-filtered data, on which all time interval changes and date ranges will be based.
  private categoryFilteredSessions: DashboardSessionData[] = [];

  // Full daily dataset for the entire data range (with zeros for missing dates)
  private fullDailyData: DashboardSessionMetrics[] = [];

  // Final chart data (any time interval), on which the dataset google charts api will be based.
  private finalChartMetrics: DashboardSessionMetrics[] = [];

  // default selected time interval period, i.e., daily
  selectedTimeInterval: TimeInterval = 'daily';

  timeIntervalOptions: { value: TimeInterval; label: string }[] = [
    { value: 'daily', label: 'Daily' },
    { value: 'weekly', label: 'Weekly' },
    { value: 'monthly', label: 'Monthly' }
  ];

  // Supported languages from backend
  private supportedLanguages: Language[] = [];

  // All dynamic categorical options discovered from data
  availableSessionTypes: string[] = [];
  availableStatuses: string[] = [];
  availableLanguages: string[] = [];
  availableDeliveryModes: string[] = [];

  // Selected categorical options - arrays for multi-selection, default to ['all']
  selectedSessionTypes: string[] = ['all'];
  selectedLanguages: string[] = ['all'];
  selectedStatuses: string[] = ['all'];
  selectedDeliveryModes: string[] = ['all'];

  // the timestamp of the earliest session date in the whole dataset, left boundary of the slider
  minDateMs: number = 0;
  // the timestamp of the latest session date in the whole dataset, right boundary of the slider
  maxDateMs: number = 0;

  // Date range slider properties: left and right thumbs of the slider
  sliderStartThumb: number = 0;
  sliderEndThumb: number = 0;

  // Google Charts Dashboard properties
  private dashboard: any = null;
  private dateRangeFilter: any = null;
  private lineChart: any = null;


  constructor(
    public dialogRef: MatDialogRef<ChatbotDashboard>,
    @Inject(MAT_DIALOG_DATA) private data: any,
    private chatbotSessionDataService: ChatbotSessionDataService,
    private chatbotService: ChatbotService,
    private ngZone: NgZone,
    private snackbarService: SnackbarService
  ) {
    // Data is just the Chatbot object
    this.chatbot = this.data;
  }


  async ngOnInit(): Promise<void> {
    // Load Google Charts and wait for it to be ready
    const chartsLoaded = await this.loadGoogleCharts();
    if (!chartsLoaded) {
      return;
    }

    this.loadSupportedLanguages();

    this.loadSessionDataAndRenderDashboard();
  }


  ngAfterViewInit(): void {

  }

  ngOnDestroy(): void {
    // Cleanup subscriptions to prevent memory leaks
    if (this.sessionDataSubscription) {
      this.sessionDataSubscription.unsubscribe();
    }
  }


  // ============================================================================
  // INITIALIZATION METHODS
  // ============================================================================

  /**
   * Load Google Charts library
   * Returns true if successful, false if failed (with error handling)
   */
  private async loadGoogleCharts(): Promise<boolean> {
    try {
      await new Promise<void>((resolve, reject) => {

        // If Google Charts is already fully loaded, resolve immediately
        if (typeof google !== 'undefined' && google.charts && google.visualization) {
          resolve();
          return;
        }

        // Function to load the packages after loader.js is available
        const loadPackages = () => {
          google.charts.load('current', {'packages': ['corechart', 'controls']});

          // google.charts.load() returns a Promise!
          google.charts.setOnLoadCallback(() => {
            resolve();
            return;
          });
        };

        // Check if loader.js is already loaded
        if (typeof google !== 'undefined' && google.charts) {
          loadPackages();
        } else {
          // Need to load loader.js first
          const script = document.createElement('script');
          script.type = 'text/javascript';
          script.src = 'https://www.gstatic.com/charts/loader.js';
          script.onload = () => {
            loadPackages();
          };
          script.onerror = () => {
            reject(new Error('Failed to load Google Charts'));
          };
          document.head.appendChild(script);
        }
      });

      return true;

    } catch (error) {
      console.error('Error loading Google Charts:', error);
      this.snackbarService.openSnackBar(
        'Error loading chart library. Please try again later.',
        'error',
        5000
      );
      this.isLoading = false;
      this.dialogRef.close();
      return false;
    }
  }


  /**
   * Load supported languages from backend
   */
  private loadSupportedLanguages() {
    this.chatbotService.getSupportedLanguages().subscribe({
      next: (languages: Language[]) => {
        this.supportedLanguages = languages;
      },
      error: (error) => {
        console.error('Error loading supported languages', error);
        // Set default languages if API fails
        this.supportedLanguages = [
          { code: 'en', name: 'English' },
          { code: 'es', name: 'Spanish' },
          { code: 'fr', name: 'French' },
          { code: 'pt', name: 'Portuguese' }
        ];
      }
    });
  }


  /**
   * Load session data from backend, pre-process session data to extract all available categorical options, and identify date range
   * and apply filters/selections with default values (categorical = all, time interval = daily, and date range = all)
   * and render dashboard
   */
  private loadSessionDataAndRenderDashboard() {
    // Explicitly set loading state
    this.isLoading = true;

    // Check if chatbot has an ID
    if (!this.chatbot?.id) {
      console.error('No chatbot ID provided');
      this.snackbarService.openSnackBar(
        'No chatbot ID provided. Unable to load session data.',
        'error',
        5000
      );
      this.isLoading = false;
      this.dialogRef.close();
      return;
    }

    // Load data from backend
    this.sessionDataSubscription = this.chatbotSessionDataService.getChatbotSessionData(this.chatbot.id).subscribe({
      next: (data: DashboardSessionData[]) => {
        this.sessionData = data;

        // Check if there's no data
        if (this.sessionData.length === 0) {
          this.snackbarService.openSnackBar(
            'No session data is available for this chatbot yet. Start creating chatbot sessions to see analytics.',
            'warning',
            5000
          );
          this.isLoading = false;
          this.dialogRef.close();
          return;
        }

        // Pre-process session data to extract all available categorical options, and identify date range
        this.preProcessSessionData();

        // Use hierarchical filtering system (i.e., categorical filters -> time interval -> date range) for initial load
        // onCategoricalFilterChange method cascades through all levels and render chart
        this.onCategoricalFilterChange();

      },
      error: (error) => {
        console.error('Error loading session data', error);
        this.snackbarService.openSnackBar(
          'Error loading session data. Please try again later.',
          'error',
          5000
        );
        this.isLoading = false;
        this.dialogRef.close();
      }
    });
  }


  /**
   * Pre-process session data for the initial rendering of the chart
   * 1. extract all available categorical options
   * 2. identify min/max timestamps (date range) that will be used for two boundaries of the date range slider
   */
  private preProcessSessionData() {
    if (!this.sessionData || this.sessionData.length === 0) {
      return;
    }

    // Initialize collections for categorical options
    const sessionTypeSet = new Set<string>();
    const statusSet = new Set<string>();
    const languageSet = new Set<string>();
    const deliveryModeSet = new Set<string>();

    // Initialize min/max with safe values for efficient comparison
    let minTimestamp = Number.MAX_SAFE_INTEGER;
    let maxTimestamp = Number.MIN_SAFE_INTEGER;

    // Single pass through data - identify min/max timestamps, and extract categorical options
    this.sessionData.forEach(session => {
      // Extract categorical options (for filtering dropdowns)
      const sessionType = session.is_anonymous ? 'anonymous' : 'registered';
      sessionTypeSet.add(sessionType);

      if (session.status) {
        statusSet.add(session.status);
      }

      if (session.delivery_type) {
        deliveryModeSet.add(session.delivery_type);
      }

      const language = this.extractLanguageFromSession(session);

      languageSet.add(language);

      // Update min/max timestamps efficiently
      if (session.create_ts < minTimestamp) minTimestamp = session.create_ts;
      if (session.create_ts > maxTimestamp) maxTimestamp = session.create_ts;
    });

    // Convert categorical options set to array with alphabetical order
    this.availableSessionTypes = Array.from(sessionTypeSet).sort();
    this.availableStatuses = Array.from(statusSet).sort();
    this.availableLanguages = Array.from(languageSet).sort();
    this.availableDeliveryModes = Array.from(deliveryModeSet).sort();

    // Set date boundaries
    this.minDateMs = this.convertToLocalDateAndMs(minTimestamp)[1];
    this.maxDateMs = this.convertToLocalDateAndMs(maxTimestamp)[1];

    // Set the initial range slider thumbs to the full data range
    this.sliderStartThumb = this.minDateMs;
    this.sliderEndThumb = this.maxDateMs;

  }


  // ============================================================================
  // EVENT HANDLERS (User Interactions)
  // ============================================================================

  /**
   * Generic selection change handler that directly uses the property name
   * Eliminates the need for mapping between filter types and property names
   */
  onCategoricalSelectionChange(propertyName: 'selectedSessionTypes' | 'selectedLanguages' | 'selectedStatuses' | 'selectedDeliveryModes', newSelections: string[]): void {

    const previousSelections = Reflect.get(this, propertyName);
    Reflect.set(this, propertyName, this.handleAllMutualExclusivity(newSelections, previousSelections));

    // Refresh the chart with new filter settings using hierarchical system
    this.onCategoricalFilterChange();
  }


  /**
   * User changes categorical filter
   */
  onCategoricalFilterChange(): void {

    // Start fresh from original session data
    this.categoryFilteredSessions = this.filterByCategory(this.sessionData);

    // Rebuild full daily dataset from filtered sessions using ORIGINAL boundaries
    this.fullDailyData = this.fillMissingDatesAndAggregate(
        this.categoryFilteredSessions,
        this.minDateMs,
        this.maxDateMs
    );

    // Apply time interval change to the chart with new category filtered data
    this.onTimeIntervalChange(this.selectedTimeInterval);

  }


  /**
   * User changes time interval
   */
  onTimeIntervalChange(newTimeInterval: TimeInterval): void {
    this.selectedTimeInterval = newTimeInterval;

    // If dashboard exists, just update the main chart with current range
    if (this.dashboard && this.fullDailyData.length > 0) {

      this.updateMainChart();

    } else { // If dashboard doesn't exist, need to set the date range and create dashboard

      this.prepareChartMetrics();

      this.createDashboard();
    }
  }


  /**
   * Downloads chatbot session data as CSV files in a ZIP archive
   */
  dataDownloadClick(): void {
    if (!this.chatbot || !this.chatbot.id) {
      console.error('No chatbot ID available for download');
      return;
    }
    this.chatbotSessionDataService.downloadChatbotSessionData(this.chatbot.id);
  }


  onClose(): void {
    this.dialogRef.close();
  }


  // ============================================================================
  // DASHBOARD CREATION & RENDERING
  // ============================================================================

  /**
   * Defer to next macrotask (event loop cycle) to ensure DOM elements are ready.
   */
  private createDashboard() {

    setTimeout(() => {
      // Check if chart container exists in DOM
      const chartDiv = document.getElementById('chart_div');
      const dashboardDiv = document.getElementById('dashboard_div');

      if (!chartDiv || !dashboardDiv || !this.finalChartMetrics || this.finalChartMetrics.length === 0) {
        return;
      }

      this.initializeAndDrawDashboard();

    }, 1);
  }


  /**
   * Initializes the Google Charts Dashboard with all components:
   * - Creates the dashboard instance
   * - Sets up the date range filter (ChartRangeFilter)
   * - Sets up the line chart
   * - Configures event listeners
   * - Draws the dashboard with the provided metrics
   */
  private initializeAndDrawDashboard() {

    try {

      // Initialize dashboard components
      this.initializeDashboard();

      // Setup event listeners
      this.setupDashboardEventListeners();

      this.drawDashboardWithMetrics(this.fullDailyData);

    } catch (error) {
      console.error('Error in initializeAndDrawDashboard:', error);
    }
  }


  /**
   * Initialize Google Charts Dashboard components
   */
  private initializeDashboard(): void {

    // Check if DOM elements exist
    const dashboardDiv = document.getElementById('dashboard_div');
    const filterDiv = document.getElementById('date_range_slider_div');
    const chartDiv = document.getElementById('chart_div');

    if (!dashboardDiv || !filterDiv || !chartDiv) {
      console.error('Required DOM elements not found');
      return;
    }

    // Create dashboard instance
    this.dashboard = new google.visualization.Dashboard(dashboardDiv);

    // Create dashboard date range filter
    this.dateRangeFilter = new google.visualization.ControlWrapper({
      'controlType': 'ChartRangeFilter',
      'containerId': 'date_range_slider_div',
      'options': {
        'filterColumnIndex': 0,
        'ui': {
          'chartType': 'LineChart',
          'chartOptions': {
            'chartArea': { 'width': '90%', 'height': '100%' },
            'hAxis': { 'baselineColor': 'none' },
            'vAxis': { 'baselineColor': 'none' },
            'backgroundColor': 'transparent',
            // Make mini-chart invisible but keep interaction
            'series': { 0: { 'color': 'transparent', 'lineWidth': 0, 'pointSize': 0 } }
          },
          'chartView': {
            'columns': [0, 1]
          },
          'minRangeSize': 86400000 // 1 day minimum
        }
      }
    });

    // Create line chart
    this.lineChart = new google.visualization.ChartWrapper({
      'chartType': 'LineChart',
      'containerId': 'chart_div',
      'options': {
        'width': '100%',
        'height': 400,
        'chartArea': { 'width': '85%', 'height': '75%', 'left': '10%', 'top': '10%' },
        'fontSize': 11,
        'lineWidth': 3,
        'pointSize': 6,
        'pointShape': 'circle',
        'legend': { 'position': 'none' },
        'vAxis': {
          'title': 'Sessions',
          'titleTextStyle': {
            'color': '#333',
            'fontSize': 14,
            'bold': false
          },
          'format': '0',  // Force integer formatting (no decimals)
          'minValue': 0,  // Start y-axis at 0 (makes sense for session counts)
          'gridlines': {
            'count': -1   // Let Google Charts determine gridline count, but with integer formatting
          }
        },
        'hAxis': {
          'format': 'M/d/yyyy',
          // 'title': 'Date'
        },
        'tooltip': {
          'isHtml': true,
          'showColorCode': true,
          'trigger': 'both'
        },
        'focusTarget': 'category',
        'selectionMode': 'single',
        'colors': ['#3366CC']
      }
    });

    // Establish dependencies, declaring that 'filter' drives 'lineChart',
    this.dashboard!.bind(this.dateRangeFilter!, this.lineChart!);
  }


  /**
   * Setup event listeners for Dashboard components
   */
  private setupDashboardEventListeners(): void {

    if (!this.dateRangeFilter) {
      console.error('Date range filter not initialized');
      return;
    }

    // Run outside Angular zone to avoid triggering change detection on every Google Charts event
    // This improves performance by preventing unnecessary Angular digest cycles
    this.ngZone.runOutsideAngular(() => {

      // Main event handler that processes range changes from DateRangeFilter
      const eventHandler = () => {
        try {

          // Run inside Angular zone to trigger change detection and update UI
          this.ngZone.run(() => {

            // Update the main chart
            this.updateMainChart();
            // Update thumb date labels to follow the slider thumbs
            this.updateThumbDateLabels();
          });

        } catch (error) {
          console.error('Error handling date range change:', error);
        }
      };

      // Fires event when DateRangeFilter state changes
      google.visualization.events.addListener(this.dateRangeFilter, 'statechange', eventHandler);
    });
  }


  /**
   * Draw dashboard with given metrics
   */
  private drawDashboardWithMetrics(metrics: DashboardSessionMetrics[]) {

    const data = this.createDataTableFromMetrics(metrics);

    // Draw the dashboard outside Angular zone to avoid event conflicts
    this.ngZone.runOutsideAngular(() => {

      // Listen for the 'ready' event to know when chart is actually rendered
      google.visualization.events.addOneTimeListener(this.dashboard, 'ready', () => {
        // Set isLoading = false AFTER chart is actually rendered
        this.ngZone.run(() => {
          this.isLoading = false;
        });

        // Add thumb labels after dashboard is drawn
        setTimeout(() => {
          this.updateThumbDateLabels();
        }, 1);
      });

      // Start drawing the dashboard (asynchronous)
      this.dashboard!.draw(data);

    });
  }


  // ============================================================================
  // CHART UPDATE METHODS
  // ============================================================================

  /**
   * Update main chart when time interval changes
   * or when called from event handler after moving slider to change date range
   */
  private updateMainChart(): void {

    // Sync our range variables from DateRangeFilter's current state
    // This ensures we have the latest date range before aggregating
    this.syncRangeFromDateRangeFilter();

    // Re-aggregate chart metrics for current time interval using exact thumb dates
    this.prepareChartMetrics();

    // Draw the main chart with aggregated data
    if (this.lineChart && this.finalChartMetrics.length > 0) {

      const data = this.createDataTableFromMetrics(this.finalChartMetrics);

      // Update only the main chart (run outside Angular zone for performance)
      this.ngZone.runOutsideAngular(() => {
        this.lineChart.setDataTable(data);
        this.lineChart.draw();
      });
    }
  }


  /**
   * Sync our range variables from DateRangeFilter's current state
   */
  private syncRangeFromDateRangeFilter(): void {
    if (!this.dateRangeFilter) {
      return;
    }

    try {
      const dateState = this.dateRangeFilter.getState();

      if (dateState?.range?.start && dateState?.range?.end) {

        // Get raw values from Google Charts
        const rawStartMs = dateState.range.start.getTime();
        const rawEndMs = dateState.range.end.getTime();

        // Normalize timestamps
        this.sliderStartThumb = this.convertToLocalDateAndMs(rawStartMs)[1];
        this.sliderEndThumb = this.convertToLocalDateAndMs(rawEndMs)[1];

      } else {
        console.warn('Could not sync range from DateRangeFilter, using current values');
      }
    } catch (error) {
      console.warn('Error syncing range from DateRangeFilter:', error);
    }
  }


  /**
   * Prepare the final ChartMetrics based on the selected date range and time interval
   */
  private prepareChartMetrics(): void {
    if (!this.fullDailyData || this.fullDailyData.length === 0) {
      this.finalChartMetrics = [];
      return;
    }

    // Filter daily data by current range using daily precision
    const filteredDailyData = this.fullDailyData.filter(metric =>
      metric.dateLabelMs >= this.sliderStartThumb && metric.dateLabelMs <= this.sliderEndThumb
    );

    // Aggregate filtered data based on selected time interval
    switch (this.selectedTimeInterval) {
      case 'daily':
        this.finalChartMetrics = filteredDailyData;
        break;
      case 'weekly':
        this.finalChartMetrics = this.aggregateToTimeInterval(filteredDailyData, 'weekly');
        break;
      case 'monthly':
        this.finalChartMetrics = this.aggregateToTimeInterval(filteredDailyData, 'monthly');
        break;
      default:
        this.finalChartMetrics = filteredDailyData;
    }
  }


  // ============================================================================
  // DATA PROCESSING HELPERS
  // ============================================================================

  /**
   * Filter each session by current categorical selections
   */
  private filterByCategory(inputSessions: DashboardSessionData[]): DashboardSessionData[] {
    return inputSessions.filter(session => {
      // Session type filter
      if (!this.selectedSessionTypes.includes('all')) {
        const sessionType = session.is_anonymous ? 'anonymous' : 'registered';
        if (!this.selectedSessionTypes.includes(sessionType)) return false;
      }

      // Status filter
      if (!this.selectedStatuses.includes('all')) {
        if (!session.status || !this.selectedStatuses.includes(session.status)) return false;
      }

      // Language filter
      if (!this.selectedLanguages.includes('all')) {
        const language = this.extractLanguageFromSession(session);
        if (!this.selectedLanguages.includes(language)) return false;
      }

      // Delivery mode filter
      if (!this.selectedDeliveryModes.includes('all')) {
        if (!session.delivery_type || !this.selectedDeliveryModes.includes(session.delivery_type)) return false;
      }

      return true;
    });
  }


  /**
   * Aggregate count of sessions to daily metrics and fill for missing dates in the selected date range
   */
  private fillMissingDatesAndAggregate(
    filteredSessions: DashboardSessionData[],
    startMs: number,
    endMs: number
  ): DashboardSessionMetrics[] {
    // First, aggregate existing Count of sessions by date
    const sessionsByDate = new Map<string, DashboardSessionData[]>();
    filteredSessions.forEach(session => {
      // Use local date label for aggregation
      const dateLabel = this.convertToLocalDateAndMs(session.create_ts)[0];
      if (!sessionsByDate.has(dateLabel)) {
        sessionsByDate.set(dateLabel, []);
      }
      sessionsByDate.get(dateLabel)!.push(session);
    });

    // Then fill missing dates in range
    const filledMetrics: DashboardSessionMetrics[] = [];

    const startDate = startMs;
    const endDate = endMs;
    let currentDate = startDate;

    while (currentDate <= endDate) {
      const dateLabel = this.convertToLocalDateAndMs(currentDate)[0]; // this.formatLocalDate(currentDate);

      if (sessionsByDate.has(dateLabel)) {
        // Aggregate existing count of sessions of this date into daily metrics
        const sessionsForDate = sessionsByDate.get(dateLabel)!;
        filledMetrics.push({
          dateLabel: dateLabel,
          dateLabelMs: currentDate,
          timeInterval: 'daily',
          totalSessions: sessionsForDate.length // total Count of sessions of this date
        });
      } else {
        // Fill zero-value metric for missing date
        filledMetrics.push(this.createZeroMetric(dateLabel, currentDate));
      }

      // increment by 1 day in milliseconds
      currentDate = currentDate + 86400000;
    }

    return filledMetrics;
  }


  /**
   * Aggregate daily metrics to weekly or monthly metrics
   */
  private aggregateToTimeInterval(dailyMetrics: DashboardSessionMetrics[], interval: 'weekly' | 'monthly'): DashboardSessionMetrics[] {
    if (!dailyMetrics || dailyMetrics.length === 0) {
      return [];
    }

    const aggregatedMap = new Map<string, DashboardSessionMetrics>();

    dailyMetrics.forEach(dailyMetricForOneDay => {
      const date = new Date(dailyMetricForOneDay.dateLabelMs);

      let periodStart: Date;
      let periodKey: string;

      if (interval === 'weekly') {
        // Get Sunday of the week for this date
        periodStart = this.getSundayOfWeek(date);
      } else { // monthly
        // Get first day of the month for this date
        periodStart = new Date(date.getFullYear(), date.getMonth(), 1);
      }

      periodKey = this.convertToLocalDateAndMs(periodStart.getTime())[0];

      if (!aggregatedMap.has(periodKey)) {
        // Create new aggregated metric
        aggregatedMap.set(periodKey,
            this.createZeroMetric(periodKey, periodStart.getTime(), interval));
      }

      // Aggregate daily metric into period metric
      const aggregatedMetric = aggregatedMap.get(periodKey)!;
      aggregatedMetric.totalSessions += dailyMetricForOneDay.totalSessions;

    });

    // Convert to sorted array
    return Array.from(aggregatedMap.values()).sort((a, b) => a.dateLabelMs - b.dateLabelMs);
  }


  /**
   * Creates a Google Charts DataTable from an array of dashboard metrics.
   * Each metric is converted to a row with [Date, Sessions] format.
   */
  private createDataTableFromMetrics(metrics: DashboardSessionMetrics[]): any {
    const data = new google.visualization.DataTable();
    data.addColumn('date', 'Date');
    data.addColumn('number', 'Sessions');

    metrics.forEach(metric => {
      data.addRow([new Date(metric.dateLabelMs), metric.totalSessions]);
    });

    return data;
  }


  // ============================================================================
  // UTILITY/HELPER METHODS
  // ============================================================================

  /**
   * a helper method that helps consolidate session data to daily basis
   * Convert/round milliseconds to local date label string and its milliseconds
   * Use dateLabel for time interval grouping, timestamp for calculations
   */
  private convertToLocalDateAndMs(utcMillis: number): [string, number] {
    const dateLabel = new Date(utcMillis).toLocaleDateString('en-US');
    const dateLabelMs = new Date(dateLabel).getTime();
    return [dateLabel, dateLabelMs];
  }


  /**
   * Extract language from one session data
   */
  private extractLanguageFromSession(session: DashboardSessionData): string {
    if (session.data_slots_json) {
      try {
        const dataSlots = JSON.parse(session.data_slots_json);
        const languageCode = dataSlots.language || 'en';

        const language = this.supportedLanguages.find(lang => lang.code === languageCode);
        return language ? language.name : 'English';
      } catch (e) {
        return 'English';
      }
    }
    return 'English';
  }


  /**
   * Create zero-value metric for missing date
   */
  private createZeroMetric(dateLabel: string, dateMs: number, timeInterval: TimeInterval = 'daily'): DashboardSessionMetrics {
    return {
      dateLabel: dateLabel,
      dateLabelMs: dateMs,
      timeInterval: timeInterval,
      totalSessions: 0,
    };
  }


  /**
   * Get the Sunday of the week for a given date, used as the date label for weekly time interval
   */
  private getSundayOfWeek(date: Date): Date {

    const daysToSubtract = date.getDay(); // Sunday = 0, so subtract 0; Monday = 1, so subtract 1, etc.

    const sunday = new Date(date);
    sunday.setDate(date.getDate() - daysToSubtract);

    return sunday;
  }


  /**
   * Format label for display in categorical filter dropdowns
   */
  formatLabel(text: string): string {
    // Convert text to more readable format (e.g., "USER_ENDED" → "User Ended")
    // "SMS" is a special case that should not be converted
    return text === "SMS" ? "SMS" : text.split('_').map(word =>
      word.charAt(0).toUpperCase() + word.slice(1).toLowerCase()
    ).join(' ');
  }


  /**
   * Handles the mutual exclusivity logic for "All" option
   * - If user clicks "All", deselect everything else
   * - If user clicks any other option, deselect "All"
   * - If nothing is selected, default to "All"
   */
  private handleAllMutualExclusivity(newSelections: string[], previousSelections: string[]): string[] {
    if (!newSelections || newSelections.length === 0) {
      // If nothing selected, default to "All"
      return ['all'];
    }

    // Detect what was added/removed by comparing with previous selections
    const wasAllPreviouslySelected = previousSelections.includes('all');
    const isAllCurrentlySelected = newSelections.includes('all');

    if (isAllCurrentlySelected && !wasAllPreviouslySelected) {
      // User just clicked "All" - deselect everything else
      return ['all'];
    }

    if (!isAllCurrentlySelected && wasAllPreviouslySelected) {
      // User deselected "All" - keep the other selections
      return newSelections.filter(item => item !== 'all');
    }

    if (isAllCurrentlySelected && wasAllPreviouslySelected && newSelections.length > 1) {
      // "All" was already selected, user clicked something else - deselect "All"
      return newSelections.filter(item => item !== 'all');
    }

    // Default case - return selections as-is
    return newSelections;
  }


  // ============================================================================
  // UI HELPERS
  // ============================================================================

  /**
   * Update thumb date labels to follow the date range selector thumbs
   */
  private updateThumbDateLabels(): void {
    // Remove existing labels
    const existingContainer = document.querySelector('.date-labels-container');
    if (existingContainer) {
      existingContainer.remove();
    }

    // Get the filter div to position labels relative to it
    const filterDiv = document.getElementById('date_range_slider_div');
    if (!filterDiv) {
      return;
    }

    // Calculate thumb positions
    const { startThumbX, endThumbX } = this.calculateThumbPositions();

    // Create labels container
    const labelsContainer = document.createElement('div');
    labelsContainer.className = 'date-labels-container';
    labelsContainer.style.cssText = `
      position: absolute;
      top: 100%;
      left: 0;
      right: 0;
      height: 30px;
      pointer-events: none;
      z-index: 1000;
    `;

    // Create start date label
    const startLabel = this.createThumbLabel(this.sliderStartThumb, startThumbX, 'start-date');
    // Create end date label
    const endLabel = this.createThumbLabel(this.sliderEndThumb, endThumbX, 'end-date');

    // Add labels to container
    labelsContainer.appendChild(startLabel);
    labelsContainer.appendChild(endLabel);

    // Add container to filter div
    filterDiv.style.position = 'relative';
    filterDiv.appendChild(labelsContainer);
  }


  /**
   * Calculate thumb positions for date labels
   */
  private calculateThumbPositions(): { startThumbX: number; endThumbX: number } {
    // Chart area calculations (5% margins on each side)
    const chartMargin = 0.05;
    const usableWidth = 0.9; // 90% of total width

    // Get filter div width
    const filterDiv = document.getElementById('date_range_slider_div');
    const totalWidth = filterDiv ? filterDiv.offsetWidth : 800;

    // Calculate data range ratios
    const totalDataRange = this.maxDateMs - this.minDateMs;
    const startRatio = (this.sliderStartThumb - this.minDateMs) / totalDataRange;
    const endRatio = (this.sliderEndThumb - this.minDateMs) / totalDataRange;

    // Map to pixel positions
    const chartMarginPx = totalWidth * chartMargin;
    const usableWidthPx = totalWidth * usableWidth;

    const startThumbX = chartMarginPx + (startRatio * usableWidthPx);
    const endThumbX = chartMarginPx + (endRatio * usableWidthPx);

    return { startThumbX, endThumbX };
  }


  /**
   * create Thumb Label with CSS effects
   */
  private createThumbLabel(
    dateMs: number,
    positionX: number,
    labelType: 'start-date' | 'end-date'
  ): HTMLDivElement {
    const label = document.createElement('div');
    label.className = `thumb-date-label ${labelType}`;
    label.textContent = new Date(dateMs).toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric'
    });
    label.style.cssText = `
    position: absolute;
    left: ${positionX}px;
    transform: translateX(-50%);
    background-color: rgba(51, 102, 204, 0.9);
    color: white;
    padding: 4px 8px;
    border-radius: 4px;
    font-size: 11px;
    font-weight: bold;
    box-shadow: 0 2px 4px rgba(0,0,0,0.2);
    white-space: nowrap;
  `;
    return label;
  }
}
