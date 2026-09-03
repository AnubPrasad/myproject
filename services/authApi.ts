import api from "./api";

export interface RegisterRequest {
    fullname: string;
    email: string;
    password: string;
}

export interface LoginRequest {
    email: string;
    password: string;
}

export interface AuthResponse {
    token: string;
    userId: number;
    email: string;
    fullName: string;
}
export interface UserResponse {
    id: number;
    email: string;
    fullName: string;
}
export const getCurrentUser = async (): Promise<UserResponse> => {

    const response = await api.get<UserResponse>(
        "/auth/me"
    );
    return response.data;
};
export const register = async (
    data: RegisterRequest
): Promise<AuthResponse> => {

    const response = await api.post<AuthResponse>(
        "/auth/register",
        data
    );

    return response.data;
};


export const login = async (
    data: LoginRequest
): Promise<AuthResponse> => {

    const response = await api.post<AuthResponse>(
        "/auth/login",
        data
    );

    return response.data;
};