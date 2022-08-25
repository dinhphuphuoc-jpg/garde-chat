import { Component, OnInit } from '@angular/core';
import {UserService} from "../service/user.service";
import {Request} from "../models/request.model";
import {DialogEditUserComponent} from "../dialog-edit-user/dialog-edit-user.component";
import {MatDialog} from "@angular/material/dialog";

@Component({
  selector: 'app-manage-users',
  templateUrl: './manage-users.component.html',
  styleUrls: ['./manage-users.component.scss']
})
export class ManageUsersComponent implements OnInit {

  public users: Request[] = [];
  displayedColumns: string[] = ['id', 'name','status', 'actions'];
  loading: boolean = false;

  constructor(private userService: UserService,
              private dialog: MatDialog,) { }

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers() {
    this.loading = true;

    this.userService.getAll().subscribe( (result: Request[]) => {
      this.users = result;
      this.loading = false;
    });
  }

  resetPasswordClick(user: Request) {
    let newPassword = prompt('Enter the new password for user '+user.userName+':');
    if (newPassword) {
      this.userService.changePassword(user, newPassword).subscribe( () => {
        console.log('password changed.');
      });
    }


    console.log(newPassword);
  }

  newUserClick(){
    let newUser: Request = {
      userName: '',
      userPwd: '',
      roles: [],
      enabled: true,
    }
    this.openEditUserDialog(newUser);
  }

  editUserClick(id: number) {
    let selectedUser: Request | undefined = this.users.find( u => u.id === id);
    if (selectedUser) {
      this.openEditUserDialog(selectedUser);
    }
  }

  toggleUser(e: any, user: Request) {
    user.enabled = e.checked;
    this.userService.updateUser(user).subscribe( ()=> {

    }, (errorResponse: any) => {
      user.enabled = !e.checked;
      alert(errorResponse.error.errorMessage);
    } )

  }

  private openEditUserDialog(user: Request) {
    const dialogRef = this.dialog.open(DialogEditUserComponent, {
      data: user,
    });

    dialogRef.afterClosed().subscribe((result: Request) => {
      if (result) {
        if (!result.id) {
          this.userService.createUser(result).subscribe((r:any) => {
            // console.log(r);
            this.loadUsers();
          }, (errorResponse: any) => {
            alert(errorResponse.error.errorMessage);
          });
        } else {
          this.userService.updateUser(result).subscribe(() => {
            this.loadUsers();
          }, (errorResponse: any) => {
            alert(errorResponse.error.errorMessage);
          });
        }

      } else {
        console.log('Clicked cancel');
      }
    });
  }

}
