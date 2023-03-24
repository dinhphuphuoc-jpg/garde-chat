import { Component, OnInit } from '@angular/core';
import {UserService} from "../service/user.service";
import {UserDescriptor} from "../models/user-descriptor.model";
import {DialogEditUserComponent} from "../dialog-edit-user/dialog-edit-user.component";
import {MatDialog} from "@angular/material/dialog";
import {DialogEditUserBotCustodianship} from "../dialog-edit-user-bot-custodianship/dialog-edit-user-bot-custodianship";

@Component({
  selector: 'app-manage-users',
  templateUrl: './manage-users.component.html',
  styleUrls: ['./manage-users.component.scss']
})
export class ManageUsersComponent implements OnInit {

  public users: UserDescriptor[] = [];
  displayedColumns: string[] = ['id', 'name','status', 'actions'];
  loading: boolean = false;
  userAuthorized = false;

  constructor(private userService: UserService,
              private dialog: MatDialog,) { }

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers() {
    this.loading = true;

    this.userService.getAll().subscribe(
        {
          next: (v: any) => {
            this.users = v;
            this.loading = false;
            this.userAuthorized = true;
          },
          error: (e: Error) => {
            console.log('Error happened here. ',e);
            this.loading = false;
            this.userAuthorized = false;
          },
          complete: () => {/*do nothing*/}
        }
    );
  }

  resetPasswordClick(user: UserDescriptor) {
    let newPassword = prompt('Enter the new password for user '+user.userName+':');
    if (newPassword) {
      this.userService.changePassword(user, newPassword).subscribe( () => {
        console.log('password changed.');
      });
    }
  }

  newUserClick(){
    let newUser: UserDescriptor = {
      userName: '',
      userPwd: '',
      roles: [],
      enabled: true,
    }
    this.openEditUserDialog(newUser);
  }

  editUserClick(id: number) {
    let selectedUser: UserDescriptor | undefined = this.users.find(u => u.id === id);
    if (selectedUser) {
      this.openEditUserDialog(selectedUser);
    }
  }


  editUserChatbotCustodianshipClick(id: number) {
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
    const dialogRef = this.dialog.open(DialogEditUserBotCustodianship, {
      data: userDescriptor,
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
    const dialogRef = this.dialog.open(DialogEditUserComponent, {
      data: user,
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
