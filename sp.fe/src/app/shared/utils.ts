import { jwtDecode } from 'jwt-decode';
import { AuthConstants } from './constants/auth.constants';
import { IJwtPayload } from './models/jwt-payload.models';

export class Utils {
    // LOCAL STORAGE
    public static getLocalStorage(key: string) {
        try {
            return JSON.parse(localStorage.getItem(key) || '');
        } catch (error) {
            return {};
        }
    }

    public static setLocalStorage(key: string, data: any) {
        localStorage.setItem(key, JSON.stringify(data));
    }

    public static clearLocalStorage() {
        localStorage.clear();
    }

    // SESSION STORAGE
    public static setSessionStorage(key: string, data: any) {
        sessionStorage.setItem(key, data);
    }

    public static getSessionStorage(key: string) {
        return sessionStorage.getItem(key);
    }

    public static clearSessionStorage() {
        sessionStorage.clear();
    }

    public static removeSessionStorage(key: string) {
        sessionStorage.removeItem(key);
    }

    // AUTH
    public static getAccessToken(): string | undefined {
        const auth = this.getLocalStorage(AuthConstants.STORAGE_AUTH);
        return auth?.accessToken;
    }

    public static getDecodedJwtPayload(): IJwtPayload | null {
        const token = this.getAccessToken();
        if (!token) {
            return null;
        }

        try {
            return jwtDecode<IJwtPayload>(token);
        } catch (error) {
            return null;
        }
    }

    // Không có token, token sai định dạng hoặc đã quá hạn (exp tính bằng giây) đều coi là hết hạn
    public static isTokenExpired(): boolean {
        const payload = this.getDecodedJwtPayload();
        return !payload || payload.exp * 1000 <= Date.now();
    }

    public static refreshData(data: any) {
        return JSON.parse(JSON.stringify(data));
    }

    public static transformMoney(num: number, ...args: any[]): string {
        const value = `${num}`;
        if (value === '' || value === null || typeof value === 'undefined') {
            return '';
        }

        let locales = 'vi-VN';
        const cur = Number(value);

        if (args.length > 0) {
            locales = args[0];
        }

        const result = new Intl.NumberFormat(locales).format(cur);
        return result === 'NaN' ? '' : result;
    }

    // Date của p-datepicker -> chuỗi yyyy-MM-dd theo giờ máy (toISOString sẽ lệch ngày vì đổi sang UTC)
    public static toDateParam(date: Date | null | undefined): string | undefined {
        if (!date) return undefined;
        const month = `${date.getMonth() + 1}`.padStart(2, '0');
        const day = `${date.getDate()}`.padStart(2, '0');
        return `${date.getFullYear()}-${month}-${day}`;
    }

    // Bỏ các tham số rỗng trước khi đưa lên query string
    public static toParams(query: object): Record<string, any> {
        return Object.fromEntries(Object.entries(query).filter(([, value]) => value !== undefined && value !== null && value !== ''));
    }

    // Lưu file nhận từ API xuống máy
    public static downloadFile(file: Blob, fileName: string) {
        const url = URL.createObjectURL(file);
        const link = document.createElement('a');
        link.href = url;
        link.download = fileName;
        link.click();
        URL.revokeObjectURL(url);
    }

    public static log(titleError: string, error?: any) {
        console.log(`%c ${titleError} `, 'background:black; color: red', error);
    }
}
