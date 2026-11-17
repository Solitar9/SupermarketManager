import { IViewUser } from '@/models/user.models';
import { Injectable, signal } from '@angular/core';

@Injectable({
    providedIn: 'root'
})
export class SharedService {
    private _currentUser = signal<IViewUser | null>(null);

    currentUser = this._currentUser.asReadonly();

    public setCurrentUser(data: IViewUser | null) {
        this._currentUser.set(data);
    }

    public clearAll() {
        this.setCurrentUser(null);
    }
}
