// leave.guard.ts

import { Injectable } from '@angular/core';
import { CanDeactivate } from '@angular/router';
import { Observable } from 'rxjs';

export interface CanLeaveCanvas {
    canLeaveCanvas: () => Observable<boolean> | Promise<boolean> | boolean;
}

@Injectable({
    providedIn: 'root'
})
export class LeaveGuard implements CanDeactivate<CanLeaveCanvas> {
    canDeactivate(component: CanLeaveCanvas) {
        return component.canLeaveCanvas ? component.canLeaveCanvas() : true;
    }
}