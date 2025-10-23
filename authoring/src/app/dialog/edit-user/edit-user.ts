import {Component, Inject} from '@angular/core';
import {MAT_DIALOG_DATA, MatDialogClose, MatDialogModule, MatDialogRef} from "@angular/material/dialog";
import {SharedMaterialModule} from '../../shared-material.module';
import {UserDescriptor} from '../../models/user-descriptor.model';
import {FormsModule} from '@angular/forms';

@Component({
  selector: 'app-edit-user',
  imports: [SharedMaterialModule, FormsModule, MatDialogClose],
  templateUrl: './edit-user.html',
  styleUrl: './edit-user.scss'
})
export class EditUser {
  public user: UserDescriptor;


  user_roles: any = [
    {name:'User', value:'ROLE_USER', selected: false},
    {name:'Admin', value:'ROLE_ADMIN', selected: false},
  ];

  constructor(
    public dialogRef: MatDialogRef<EditUser>,
    @Inject(MAT_DIALOG_DATA) private data: UserDescriptor,

  ) {
    this.user = data;
  }

  ngOnInit(): void {
    this.user_roles[0].selected = false;
    this.user_roles[1].selected = false;

    if (this.user.roles.find( r => r === "ROLE_USER")) {
      this.user_roles[0].selected = true;
    }
    if (this.user.roles.find( r => r === "ROLE_ADMIN")) {
      this.user_roles[1].selected = true;
    }
  }

  isUsernamePwdDisabled(): boolean {
    if (this.user.id) {
      return true;
    } else {
      return false;
    }

  }

  canClickOk(): boolean {
    if (!this.user.id) { //if a new user, we need password, username and at least one role
      if (this.user.userPwd.trim().length === 0)
        return false
    }

    if (this.user.userName.trim().length === 0) return false;
    if (!this.user_roles[0].selected && !this.user_roles[1].selected) return false;

    return true;

  }

  onOkClick(): void {
    this.user.roles = [];
    if (this.user_roles[0].selected)
      this.user.roles.push("ROLE_USER");
    if (this.user_roles[1].selected)
      this.user.roles.push("ROLE_ADMIN");
  }

  onNoClick(): void {
    this.dialogRef.close();
  }

}
