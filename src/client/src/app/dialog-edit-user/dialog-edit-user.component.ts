import {Component, Inject, OnInit} from '@angular/core';
import {Request} from "../models/request.model";
import {MAT_DIALOG_DATA, MatDialogRef} from "@angular/material/dialog";

@Component({
  selector: 'app-dialog-edit-user',
  templateUrl: './dialog-edit-user.component.html',
  styleUrls: ['./dialog-edit-user.component.scss']
})
export class DialogEditUserComponent implements OnInit {

  public user: Request;

  user_roles: any = [
    {name:'User', value:'ROLE_USER', selected: false},
    {name:'Admin', value:'ROLE_ADMIN', selected: false},
  ];

  selectedRoles: Set<string> = new Set<string>();

  constructor(
      public dialogRef: MatDialogRef<DialogEditUserComponent>,
      @Inject(MAT_DIALOG_DATA) private data: Request,

  ) {
    this.user = data;
  }

  ngOnInit(): void {
  }

  isUsernamePwdDisabled(): boolean {
    if (this.user.id) {
      return true;
    } else {
      return false;
    }

  }

  onChangeCategory(event: any, role: any) {
    this.selectedRoles.add(role.value);
  }

  onNoClick(): void {
    this.dialogRef.close();
  }


}
