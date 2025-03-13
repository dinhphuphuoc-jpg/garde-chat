import { Injectable } from '@angular/core';
import {MatSnackBar} from "@angular/material/snack-bar";

@Injectable({
  providedIn: 'root'
})

@Injectable()
export class SnackbarService {
  constructor(private matSnackBar: MatSnackBar) {
  }

  openSnackBar(message: string, type: 'success' | 'warning' | 'error', duration?: number): void {
    this.matSnackBar.open(message, 'Close', {
      duration: duration ? duration: 3000, // Auto-dismiss after 3 seconds by default
      panelClass: [`${type}-snackbar`], // Apply the appropriate class
      horizontalPosition: 'right',
      verticalPosition: 'top',
    });
  }
}