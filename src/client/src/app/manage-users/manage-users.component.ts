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
  dataSource: any;
  loading: boolean = false;

  constructor(private userService: UserService,
              private dialog: MatDialog,) { }

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers() {
    this.loading = true;

    this.userService.getAll().subscribe( (result: Request[]) => {
      console.log('users loaded');
      this.users = result;
      this.dataSource = result;
      this.loading = false;
    });
  }

  resetPasswordClick(id: number) {
    alert('reset pwd for ' + id);
  }

  newUserClick(){
    let newUser: Request = {
      userName: '',
      userPwd: '',
      roles: []
    }
    this.openEditUserDialog(newUser);
  }

  editUserClick(id: number) {
    let selectedUser: Request | undefined = this.users.find( u => u.id === id);
    if (selectedUser) {
      this.openEditUserDialog(selectedUser);
    }
  }

  private openEditUserDialog(user: Request) {
    const dialogRef = this.dialog.open(DialogEditUserComponent, {
      data: user,
    });

    dialogRef.afterClosed().subscribe((result: Request) => {
      if (result) {
        if (result.id) {
          this.userService.createUser(result).subscribe(() => {
            this.loadUsers();
          });
        } else {
          this.userService.updateUser(result).subscribe(() => {
            this.loadUsers();
          });
        }

      } else {
        console.log('Clicked cancel');
      }
    });
  }

}
