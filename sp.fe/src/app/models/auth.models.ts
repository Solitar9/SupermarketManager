export interface ILogin {
    username: string;
    password: string;
}

export interface ILoginResponse {
    accessToken: string;
    tokenType: string;
    expiresIn: number;
}
