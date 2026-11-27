export type IColumn = {
    header: string;
    field?: string;
    headerContainerClass?: string;
    headerContainerStyle?: string;
    cellClass?: string;
    cellStyle?: string;
    cellViewType?: string;
    cellRender?: string;
    /**
     * DATE FORMAT kết hợp với cellViewType = 'DATE'
     */
    dateFormat?: string;
    customComponent?: any;
    /**
     * CLICK LINK CELL
     */
    clickable?: boolean;
    isFrozenRight?: boolean;
    /**
     * KẾT HỢP VỚI cellViewType = 'STATUS'
     * @param rowData
     * @returns màu của p-tag, chỉ nhận các giá trị PrimeNG hỗ trợ
     */
    statusSeverityFunction?: (rowData: any) => TagSeverity;
};

// Các màu p-tag của PrimeNG (dùng cho cột STATUS)
export type TagSeverity = 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast';

export type ICustomEmit<T> = {
    type: string;
    data: T;
};
