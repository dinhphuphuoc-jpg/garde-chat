import {AfterViewInit, Component, OnInit} from '@angular/core';
import {Router, RouterModule, RouterOutlet} from '@angular/router';
import {MatIconRegistry} from '@angular/material/icon';
import {DomSanitizer} from '@angular/platform-browser';
import {AuthService} from './service/auth-service';
import {GreetingService} from './service/greeting-service';
import {SharedMaterialModule} from './shared-material.module';


@Component({
  selector: 'app-root',
  imports: [RouterOutlet, SharedMaterialModule, RouterModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App implements OnInit, AfterViewInit{
  isChatapp: boolean = true;
  isReadme: boolean = true;
  appBuildInfo: string | undefined;
  appEnvironment: string | undefined;


  constructor(
              public router: Router,
              private authService: AuthService,
              private greetingService: GreetingService,
              private matIconRegistry: MatIconRegistry,
              private domSanitizer: DomSanitizer) {

    this.matIconRegistry.addSvgIcon("UofULogo", this.domSanitizer.bypassSecurityTrustResourceUrl("assets/UofU_logo.svg"));
    this.matIconRegistry.addSvgIcon("ollamaLogo", this.domSanitizer.bypassSecurityTrustResourceUrl("assets/ollama.svg"));
    this.matIconRegistry.addSvgIcon("usFlag", this.domSanitizer.bypassSecurityTrustResourceUrl("assets/images/flags/4x3/us.svg"));
    this.matIconRegistry.addSvgIcon("brazilFlag", this.domSanitizer.bypassSecurityTrustResourceUrl("assets/images/flags/4x3/br.svg"));
    this.matIconRegistry.addSvgIcon("spainFlag", this.domSanitizer.bypassSecurityTrustResourceUrl("assets/images/flags/4x3/es.svg"));
    this.matIconRegistry.addSvgIcon("franceFlag", this.domSanitizer.bypassSecurityTrustResourceUrl("assets/images/flags/4x3/fr.svg"));

    this.matIconRegistry.addSvgIcon("playCircleLogo", this.domSanitizer.bypassSecurityTrustResourceUrl("assets/play-circle.svg"));
  }

  ngOnInit(): void {
    // console.log(location);
    if (location.pathname.indexOf("/chatapp") === -1)
      this.isChatapp = false;
    if (location.pathname.indexOf("/readme") === -1)
      this.isReadme = false
    this.signInCheck();
    this.getAppInfo();
  }

  ngAfterViewInit() {
  }

  getAppInfo() {
    this.greetingService.getAppBuildInfo().subscribe({
      next: (value: any) => {
        this.appBuildInfo = value.buildTime;
        this.appEnvironment = value.environment;
      },
      error: (err: any) => {
        this.appBuildInfo = undefined;
        this.appEnvironment = undefined;
      },
      complete: () => {},
    })
    ;
  }


  getUsername(): string {
    return this.authService.getSignedinUser()
  }

  isLoggedUserAdmin(): boolean {
    const roles: string | null = sessionStorage.getItem('user_roles');
    if (!roles)
      return false;
    return roles.includes('ROLE_ADMIN');
  }

  signInCheck() {
    if (this.isChatapp || this.isReadme)
      return;
    let isSignedin: boolean = this.authService.isUserSignedin();

    if (!isSignedin) {
      this.router.navigateByUrl('clientsignin');
      return;
    }
  }

  goHome(){
    this.router.navigateByUrl('home');
  }

  showSideNav(): boolean {
    if (this.isChatapp ||
      this.router.url.startsWith('/authorcanvas') ||
      this.router.url === '/clientsignin' ||
      this.router.url === '/clientsignup' ||
      this.router.url === '/clientChangePassword' ||
      this.router.url === '/readme'
    ) {
      return false;
    }
    return true;
  }

  showToolbar(): boolean {
    let hasUser:boolean = this.getUsername() ? true : false;
    return hasUser;
  }

  signoutClick() {
    this.authService.signout().subscribe(value => {
      this.router.navigateByUrl('clientsignin');
    });
  }

  passwordChangeClick() {
    this.router.navigateByUrl('clientChangePassword');
    return;
  }
  manageUsersClick() {
    this.router.navigateByUrl('clientManageUsers');
    return;
  }
  manageLlmModelsClick() {
    this.router.navigateByUrl('clientManageLlmModels');
    return;
  }

  manageLlmModelConfigClick() {
    this.router.navigateByUrl('clientManageLlmModelConfig');
    return;
  }

  botsClick() {
    this.router.navigateByUrl('clientManageBots');
    return;
  }

}
