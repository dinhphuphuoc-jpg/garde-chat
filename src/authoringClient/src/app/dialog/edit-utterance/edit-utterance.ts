import {Component, Inject} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {MatButtonModule} from '@angular/material/button';
import {MAT_DIALOG_DATA, MatDialogModule, MatDialogRef} from '@angular/material/dialog';
import {MatFormFieldModule} from '@angular/material/form-field';
import {MatInputModule} from '@angular/material/input';
import {SharedMaterialModule} from '../../shared-material.module';

@Component({
  selector: 'app-edit-utterance',
  imports: [
    FormsModule,
    SharedMaterialModule,
    MatButtonModule,
    MatDialogModule,
    MatFormFieldModule,
    MatInputModule
  ],
  templateUrl: './edit-utterance.html',
  styleUrl: './edit-utterance.scss'
})
export class EditUtterance {
  public text: string;
  public label: string;

  constructor(
    public dialogRef: MatDialogRef<EditUtterance>,
    @Inject(MAT_DIALOG_DATA) public data: any,
  ) {
    this.text = ''+data.text;
    this.label = data.label;
  }

  ngOnInit() {
  }

  onNoClick(): void {
    this.dialogRef.close();
  }
}
