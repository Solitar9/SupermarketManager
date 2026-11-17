// Nội dung access token do BE (JwtProvider) sinh ra
export type IJwtPayload = {
    iss: string;
    sub: string;
    username: string;
    iat: number;
    exp: number;
};
