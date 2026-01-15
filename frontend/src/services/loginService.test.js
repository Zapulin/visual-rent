import { userHttp } from './httpService';
import {login, me} from "./loginService";

jest.mock('./httpService', () => ({
    userHttp: {
        post: jest.fn(),
        get: jest.fn(),
    },
}));

describe('Login service', () => {
    afterEach(() => {
        jest.clearAllMocks();
    });

    // call login
    describe('login', () => {
        const mockLoginData = { username: 'user', password: 'password' };

        it('should return token ID when login is successful (status 200)', async () => {
            const mockResponse = { status: 200, data: 'mock-token-id' };
            userHttp.post.mockResolvedValue(mockResponse);

            const result = await login(mockLoginData);

            expect(userHttp.post).toHaveBeenCalledWith('/auth/login', mockLoginData, {
                withCredentials: true
            });
            expect(result).toBe('mock-token-id');
        });

        it('should throw an error when status is not 200', async () => {
            const mockResponse = {
                status: 401,
                data: { message: 'Invalid credentials' }
            };
            userHttp.post.mockResolvedValue(mockResponse);

            await expect(login(mockLoginData)).rejects.toThrow('Invalid credentials');
        });

        it('should throw a default error message if error response has no message', async () => {
            const mockResponse = { status: 500, data: {} };
            userHttp.post.mockResolvedValue(mockResponse);

            await expect(login(mockLoginData)).rejects.toThrow('Error logging in.');
        });
    });

    // call me
    describe('me', () => {
        it('should call the correct endpoint with user info', async () => {
            const mockResponse = { data: { id: 1, username: 'user' } };
            userHttp.get.mockResolvedValue(mockResponse);

            const result = await me();

            expect(userHttp.get).toHaveBeenCalledWith('/auth/me', { withCredentials: true });
            expect(result).toEqual(mockResponse);
        });
    });
})