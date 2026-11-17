export interface IViewUser {
    id: number;
    username: string;
    fullName: string;
}

export interface IUpdateProfile {
    username: string;
    fullName: string;
}

export interface IChangePassword {
    currentPassword: string;
    newPassword: string;
}
