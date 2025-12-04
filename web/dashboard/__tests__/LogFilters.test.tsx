import { fireEvent, render, screen } from "@testing-library/react";
import { LogFilters } from "../components/logs/LogFilters";

describe("LogFilters", () => {
  it("notifies parent when inputs change", () => {
    const handleChange = jest.fn();
    render(<LogFilters onChange={handleChange} />);

    fireEvent.change(screen.getByPlaceholderText("Filter Service"), { target: { value: "payments" } });
    expect(handleChange).toHaveBeenCalledWith(expect.objectContaining({ serviceId: "payments" }));
  });
});
