import { Component, OnInit, ViewChild, ElementRef, AfterViewInit, OnDestroy } from '@angular/core';
import { ChatbotDashboardService } from '../service/chatbot-dashboard.service';
import { AuthService } from '../service/auth.service';
import { Router } from '@angular/router';

declare var google: any;

interface ChartDataItem {
  date: string;
  count: number;
}

@Component({
  selector: 'app-chatbot-dashboard',
  templateUrl: './chatbot-dashboard.component.html',
  styleUrls: ['./chatbot-dashboard.component.scss']
})
export class ChatbotDashboardComponent implements OnInit, AfterViewInit, OnDestroy {
  isLoading = true;
  sessionCountData: any[] = [];

  showNoDataMessage = true;
  // Table configuration
  tableData: any[] = [];
  displayedColumns: string[] = ['date', 'count'];

  // Chart configuration
  @ViewChild('chartContainer') chartContainer!: ElementRef;
  private chart: any;

  constructor(
      private dashboardService: ChatbotDashboardService,
      private authService: AuthService,
      private router: Router
  ) { }

  ngOnInit(): void {
    this.signInCheck();
    this.loadSessionCountData();

    // Load Google Charts
    this.loadGoogleCharts();
  }

  ngAfterViewInit(): void {
    // The chart will be drawn when data is available and view is initialized

    // Add window resize listener to redraw chart when window size changes
    window.addEventListener('resize', this.handleResize.bind(this));
  }

  ngOnDestroy(): void {
    // Remove resize listener when component is destroyed
    window.removeEventListener('resize', this.handleResize.bind(this));
  }

  handleResize() {
    // Redraw chart when window is resized
    if (this.chart) {
      this.drawChart();
    }
  }

  loadGoogleCharts() {
    // Load the Google Charts library
    if (typeof google !== 'undefined' && google.charts) {
      // Library already loaded
      google.charts.load('current', {'packages':['corechart']});
    } else {
      // Add script tag to load Google Charts
      const script = document.createElement('script');
      script.type = 'text/javascript';
      script.src = 'https://www.gstatic.com/charts/loader.js';
      script.onload = () => {
        google.charts.load('current', {'packages':['corechart']});
      };
      document.head.appendChild(script);
    }
  }

  signInCheck() {
    let isSignedin: boolean = this.authService.isUserSignedin();

    if (!isSignedin) {
      this.router.navigateByUrl('clientsignin');
      return;
    }
  }

  loadSessionCountData() {
    this.isLoading = true;
    console.log('Making API call to get session count data...');

    // Check if user is signed in first
    if (!this.authService.isUserSignedin()) {
      console.log('User not signed in, redirecting to sign in page');
      this.router.navigateByUrl('clientsignin');
      return;
    }

    this.dashboardService.getSessionCountByDateForAuthor().subscribe({
      next: (data: any[]) => {
        console.log('API call successful, received data:', data);
        this.sessionCountData = data;
        this.prepareChartData();
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Error loading session count data', error);
        // Check if it's an authentication error
        if (error.status === 401) {
          console.log('Authentication error, redirecting to sign in page');
          this.router.navigateByUrl('clientsignin');
          return;
        }
        // Still prepare chart data with sample data
        this.prepareChartData();
        this.isLoading = false;
      }
    });
  }

  prepareChartData() {
    console.log('Session count data:', this.sessionCountData);

    try {

      const tableData: ChartDataItem[] = [];
      // const tableData = [];

      // If no data, show appropriate message
      if (!this.sessionCountData || this.sessionCountData.length === 0) {
        console.log('No session data available');

        // Instead of sample data, show empty state
        this.tableData = [];
        this.showNoDataMessage = true; // Add this property to component

        // Don't draw chart, just return
        return;
      }

      // Reset no data flag
      this.showNoDataMessage = false;

      // Process real data...
      const sortedData = [...this.sessionCountData].sort((a, b) => {
        return new Date(a.session_date).getTime() - new Date(b.session_date).getTime();
      });

      // Transform the data for the table
      sortedData.forEach(item => {
        const date = new Date(item.session_date);
        const dateStr = `${date.getMonth() + 1}/${date.getDate()}/${date.getFullYear()}`;
        const count = parseInt(item.session_count, 10) || 0;

        tableData.push({ date: dateStr, count: count });
      });

      this.tableData = tableData;

      // Draw the chart after data is prepared
      setTimeout(() => {
        this.drawChart();
      }, 100);

    } catch (error) {
      console.error('Error preparing table data:', error);
      this.showNoDataMessage = true;
      this.tableData = [];
    }
  }


  drawChart() {
    if (!this.chartContainer || !this.tableData || this.tableData.length === 0) {
      return;
    }

    try {
      // Wait for Google Charts to be ready
      google.charts.setOnLoadCallback(() => {
        // Create the data table
        const data = new google.visualization.DataTable();
        data.addColumn('string', 'Date');
        data.addColumn('number', 'Sessions');

        // Add rows from tableData
        this.tableData.forEach(item => {
          data.addRow([item.date, item.count]);
        });

        // Set chart options optimized for line chart with interactive features
        const options = {
          // No title in chart options as we're using HTML title
          curveType: 'function', // Makes the line curved instead of straight segments
          legend: { position: 'none' },
          hAxis: {
            // Removed title for x-axis as requested
            slantedText: true,
            slantedTextAngle: 30,
            textStyle: { fontSize: 13 } // Increased font size for x-axis labels
          },
          vAxis: {
            title: 'Number of Sessions',
            titleTextStyle: { fontSize: 14 }, // Bigger font for y-axis title
            minValue: 0,
            format: '0',
            gridlines: { count: 5 }, // Reasonable number of gridlines
            textStyle: { fontSize: 12 } // Bigger font for y-axis labels
          },
          width: '100%',
          height: 450,
          chartArea: { width: '85%', height: '85%', left: '10%', top: '5%' }, // Adjusted for external title
          // Ensure responsive behavior
          fontSize: 11,
          // Ensure the chart fits in the container
          forceIFrame: false,
          containerId: 'chart_container',
          // Line chart specific options
          lineWidth: 3,
          pointSize: 6,
          pointShape: 'circle',
          // Interactive features
          animation: {
            startup: true,
            duration: 1000,
            easing: 'out'
          },
          tooltip: {
            isHtml: true,
            showColorCode: true,
            trigger: 'both' // 'focus' for selection, 'hover' for mouseover, 'both' for both
          },
          focusTarget: 'category', // Makes the entire category interactive
          selectionMode: 'multiple', // Allows selecting multiple elements
          explorer: {
            actions: ['dragToZoom', 'rightClickToReset'],
            axis: 'horizontal',
            keepInBounds: true,
            maxZoomIn: 0.2
          }
        };

        // Instantiate and draw the line chart
        this.chart = new google.visualization.LineChart(this.chartContainer.nativeElement);
        this.chart.draw(data, options);
      });
    } catch (error) {
      console.error('Error drawing chart:', error);
    }
  }


}
