import {Component, OnInit, ViewChild} from '@angular/core';
import {UserDescriptor} from '../models/user-descriptor.model';
import {MatTableDataSource} from '@angular/material/table';
import {MatSort, Sort} from '@angular/material/sort';
import {LiveAnnouncer} from '@angular/cdk/a11y';

import {MatDialog} from '@angular/material/dialog';
import {UserService} from '../service/user-service';
import {SnackbarService} from '../service/snackbar-service';
import {EditUserBotCustodianship} from '../dialog/edit-user-bot-custodianship/edit-user-bot-custodianship';
import {EditUser} from '../dialog/edit-user/edit-user';

import {SharedMaterialModule} from '../shared-material.module';
import {MatPaginator} from '@angular/material/paginator';
import {FormsModule} from '@angular/forms';

@Component({
  selector: 'app-manage-users',
  imports: [SharedMaterialModule, FormsModule],
  templateUrl: './manage-users.html',
  styleUrl: './manage-users.scss'
})
export class ManageUsers implements OnInit{


  users: UserDescriptor[] = [];
  loading: boolean = false;
  userAuthorized = false;
  tableObj={
    "displayedColumns":[],
    "dataSource":new MatTableDataSource()
  }

  filterField: string = "userName";
  filterValue: string = "";

  public keysOfTableDataArray: Array<{ columnName: string, isDisplayed: boolean, columnTitle: string }> = [
    { columnName: "id", isDisplayed: false, columnTitle: "ID" },
    { columnName: "userName", isDisplayed: true, columnTitle: "Username" },
    { columnName: "firstName", isDisplayed: true, columnTitle: "First name" },
    { columnName: "lastName", isDisplayed: true, columnTitle: "Last name" },
    { columnName: "email", isDisplayed: true, columnTitle: "Email" },
    { columnName: "phone", isDisplayed: true, columnTitle: "Phone" },
    { columnName: "comments", isDisplayed: true, columnTitle: "Comments" },
    { columnName: "enabled", isDisplayed: true, columnTitle: "Enabled" },
    { columnName: "actions", isDisplayed: true, columnTitle: "Actions" }
  ];



  // @ts-ignore
  @ViewChild(MatSort) sort: MatSort;
  // @ts-ignore
  @ViewChild(MatPaginator) paginator: MatPaginator;

  @ViewChild(MatSort, {static: false}) set content(sort: MatSort) {
    this.tableObj.dataSource.sort = sort;
  }


  constructor(private userService: UserService,
              private dialog: MatDialog,
              private snackbarService: SnackbarService,
              private _liveAnnouncer: LiveAnnouncer,) { }

  ngOnInit(): void {
    if (!this.keysOfTableDataArray.some(item => item.columnName === this.filterField)) {
      this.filterField = this.keysOfTableDataArray[0]?.columnName ?? "";
    }
    this.loadUsers();
    this.resetDisplayColumns();
  }

  /** Announce the change in sort state for assistive technology. */
  announceSortChange(sortState: Sort) {
    // This example uses English messages. If your application supports
    // multiple language, you would internationalize these strings.
    // Furthermore, you can customize the message to add additional
    // details about the values being sorted.
    if (sortState.direction) {
      this._liveAnnouncer.announce(`Sorted ${sortState.direction}ending`);
    } else {
      this._liveAnnouncer.announce('Sorting cleared');
    }
  }




  loadUsers() {
    this.loading = true;

    this.userService.getAll().subscribe(
      {
        next: (v: any) => {
          this.users = v;
          this.loading = false;
          this.userAuthorized = true;

          // @ts-ignore
          this.tableObj.dataSource = new MatTableDataSource(this.users);
          this.tableObj.dataSource.sort = this.sort;
          this.tableObj.dataSource.paginator = this.paginator;
          this.configureFilterPredicate();
          this.applyFilter();
        },
        error: (e: Error) => {
          this.loading = false;
          this.userAuthorized = false;
        },
        complete: () => {/*do nothing*/}
      }
    );
  }

  getColumnTitle(columnName: string): string {
    let arrayItem = this.keysOfTableDataArray.find(r => r.columnName === columnName);
    if (arrayItem)
      return arrayItem.columnTitle;
    return "";
  }

  formatDataIfNeeded(columnData: any, columnName: string): string | undefined {
    let formattedData: string = '';
    switch (columnName) {
      case "create_ts":
      case "finish_by":
      case "finish_ts":
      case "last_iteraction_ts":
      case "start_by":
      case "start_ts":
      case "callback_create_ts":
        if (!!!columnData)
          return undefined;
        const date = new Date(columnData);
        formattedData = date.toLocaleString();
        break;
      default:
        formattedData = columnData;
        break
    }
    return formattedData;
  }
  resetDisplayColumns() {
    this.tableObj.displayedColumns = [];

    for (let item of this.keysOfTableDataArray) {
      if (item.isDisplayed === true)
        // @ts-ignore
        this.tableObj.displayedColumns.push(item.columnName);
    }
  }

  get filterableColumns() {
    return this.keysOfTableDataArray.filter(item => item.columnName !== "actions");
  }

  applyFilter() {
    const filterText = (this.filterValue || "").trim().toLowerCase();
    this.tableObj.dataSource.filter = filterText;
    if (this.tableObj.dataSource.paginator) {
      this.tableObj.dataSource.paginator.firstPage();
    }
  }

  clearFilter() {
    this.filterValue = "";
    this.applyFilter();
  }

  private configureFilterPredicate() {
    this.tableObj.dataSource.filterPredicate = (data: any, filter: string) => {
      const field = this.filterField || "userName";
      const rawValue = (data as any)?.[field];
      return String(rawValue ?? "").toLowerCase().includes(filter);
    };
  }

  resetPasswordClick(user: UserDescriptor) {
    let newPassword = prompt('Enter the new password for user '+user.userName+':');
    if (newPassword) {
      this.userService.changePassword(user, newPassword).subscribe({
        next: (v: any) => {
          this.snackbarService.openSnackBar("Password reset successfully", "success");
        },
        error: (e: any) => {
          if (e.error && e.error.errorMessage) {
            this.snackbarService.openSnackBar(e.error.errorMessage, "error");
          } else {
            this.snackbarService.openSnackBar("Error changing password", "error");
          }
          console.log(e);
        },
        complete: () => {}
      });
    }
  }

  newUserClick(){
    let newUser: UserDescriptor = {
      userName: '',
      userPwd: '',
      firstName: '',
      lastName: '',
      email: '',
      phone: '',
      comments: '',
      roles: [],
      enabled: true,
    }
    this.openEditUserDialog(newUser);
  }

  editUserClick(id: string) {
    let selectedUser: UserDescriptor | undefined = this.users.find(u => u.id === id);
    if (selectedUser) {
      this.openEditUserDialog(selectedUser);
    }
  }


  editUserChatbotCustodianshipClick(id: string) {
    let selectedUser: UserDescriptor | undefined = this.users.find(u => u.id === id);
    if (selectedUser) {
      this.openEditUserChatbotCustodianshipDialog(selectedUser);
    }
  }

  toggleUser(e: any, user: UserDescriptor) {
    user.enabled = e.checked;
    this.userService.updateUser(user).subscribe( ()=> {

    }, (errorResponse: any) => {
      user.enabled = !e.checked;
      alert(errorResponse.error.errorMessage);
    } )

  }

  private openEditUserChatbotCustodianshipDialog(userDescriptor: UserDescriptor) {
    const clonedUserDescriptor = JSON.parse(JSON.stringify(userDescriptor));
    const dialogRef = this.dialog.open(EditUserBotCustodianship, {
      data: clonedUserDescriptor,
      disableClose: true,
    });

    dialogRef.afterClosed().subscribe((result: UserDescriptor) => {
      if (result) {
        this.userService.updateCustodianShip(result).subscribe({
          next: (v: any) => {
            this.loadUsers();
          },
          error: (e: any) => {
            alert(e.error.errorMessage);
          },
          complete: () => {/*do nothing*/
          }
        });
      } else {
        // console.log('Clicked cancel');
      }
    });
  }


  private openEditUserDialog(user: UserDescriptor) {
    const clonedUser = JSON.parse(JSON.stringify(user));
    const dialogRef = this.dialog.open(EditUser, {
      data: clonedUser,
      disableClose: true,
      width: '80%',
    });

    dialogRef.afterClosed().subscribe((result: UserDescriptor) => {
      if (result) {
        if (!result.id) {
          this.userService.createUser(result).subscribe({
            next: (v: any) => {
              this.loadUsers();
            },
            error: (e: any) => {
              alert(e.error.errorMessage);
            },
            complete: () => {/*do nothing*/
            }
          });
        } else {
          this.userService.updateUser(result).subscribe({
            next: (v: any) => {
              this.loadUsers();
            },
            error: (e: any) => {
              alert(e.error.errorMessage);
            },
            complete: () => {/*do nothing*/
            }
          });
        }
      } else {
        // console.log('Clicked cancel');
      }
    });
  }
}
