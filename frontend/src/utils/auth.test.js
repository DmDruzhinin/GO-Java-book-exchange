import { getToken, setToken, removeToken, isLoggedIn } from "./auth";

describe("auth utils", () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it("should store and get token", () => {
    setToken("abc");
    expect(getToken()).toBe("abc");
  });

  it("should remove token", () => {
    setToken("abc");
    removeToken();
    expect(getToken()).toBeNull();
  });

  it("should check isLoggedIn", () => {
    expect(isLoggedIn()).toBe(false);
    setToken("abc");
    expect(isLoggedIn()).toBe(true);
  });
});
